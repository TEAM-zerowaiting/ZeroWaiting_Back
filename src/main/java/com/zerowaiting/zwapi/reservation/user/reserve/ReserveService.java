package com.zerowaiting.zwapi.reservation.user.reserve;

import com.zerowaiting.zwapi.global.exception.BadRequestException;
import com.zerowaiting.zwapi.global.exception.NotFoundException;
import com.zerowaiting.zwapi.global.exception.UnauthorizedException;
import com.zerowaiting.zwapi.global.scheduler.timeslot.TableTimeSlotId;
import com.zerowaiting.zwapi.global.util.identity.Identity;
import com.zerowaiting.zwapi.member.user.zeropay.domain.UserAccount;
import com.zerowaiting.zwapi.member.user.zeropay.domain.UserAccountRepository;
import com.zerowaiting.zwapi.payment.user.Payment;
import com.zerowaiting.zwapi.payment.user.PaymentRepository;
import com.zerowaiting.zwapi.reservation.shared.domain.Reservation;
import com.zerowaiting.zwapi.reservation.user.myTable.dto.ReserveMenuDto;
import com.zerowaiting.zwapi.reservation.user.reserve.dto.CancelReserveRequest;
import com.zerowaiting.zwapi.reservation.user.reserve.dto.ReserveTryerRequest;
import com.zerowaiting.zwapi.store.manager.menuMgmt.MenuRepository;
import com.zerowaiting.zwapi.store.shared.menu.domain.Menu;
import com.zerowaiting.zwapi.global.scheduler.timeslot.TableTimeSlot;
import com.zerowaiting.zwapi.store.shared.table.infrastructure.TableTimeSlotRepository;
import lombok.RequiredArgsConstructor;
import com.zerowaiting.zwapi.global.enums.PaymentStatus;
import com.zerowaiting.zwapi.global.enums.ReservationStatus;
import com.zerowaiting.zwapi.reservation.shared.domain.ReserveMenu;
import com.zerowaiting.zwapi.reservation.user.reserve.dto.ReserveDetailResponse;
import com.zerowaiting.zwapi.store.manager.storeMgmt.domain.Store;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

import static com.zerowaiting.zwapi.global.util.identity.CheckRole.checkUser;
import static com.zerowaiting.zwapi.global.util.identity.IdentityGetterUtil.getIdentityInfo;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

import static com.zerowaiting.zwapi.global.enums.ReservationStatus.*;

@Service
@RequiredArgsConstructor
public class ReserveService {
    private final ReserveRepository reserveRepository;
    private final PaymentRepository paymentRepository;
    private final ReserveTransaction reserveTransaction;
    private final MenuRepository menuRepository;
    private final UserAccountRepository userAccountRepository;
    private final TableTimeSlotRepository tableTimeSlotRepository;


    public void reserveAndPay(ReserveTryerRequest request) {
        boolean pg = false;

        // 본인이 맞는지 인증
        Identity identity = getIdentityInfo();
        Long userId = identity.getId();

        // Transaction1
        // 선택한 테이블의 시간이 예약이 가능한지 체크(예약 시작 시간 + 점유 시간 했을 때 침범 안하는지까지 체크)
        // 예약 상태로 변경

        // 파라미더 객체 dto 만들자.
        List<TableTimeSlotId> tableReservationIds = reserveTransaction.checkAndReserveTable(
                userId,
                request.getStoreId(),
                request.getOccupiedTime(),
                request.getReservingTimeSlotId());

        // pg 결제(v1에서는 제로페이로 대체)
        int totalAmount = 0;
        List<Long> menuIdList = request.getReserveMenuDtoList().stream()
                .map(ReserveMenuDto::getMenuId)
                .toList();
        List<Menu> menuList = menuRepository.findAllById(menuIdList);

        for (Menu menu : menuList) {
            totalAmount += menu.getPrice();
        }

        UserAccount userAccount = userAccountRepository.findByUserId(userId)
                .orElseThrow(() -> new NotFoundException("계좌가 존재하지 않습니다."));

        if (userAccount.getMoney() >= totalAmount) pg = true;

        if (pg) {
            // Transaction2
            // 결제에 성공했다면 예약 레코드 및 결제 레코드 생성
            reserveTransaction.createReservationAndPayment(request, userId, totalAmount, menuList);
            // 결제 성공 알림 보내기
        } else {
            // Transaction3
            // 결제에 실패했다면 선택한 테이블의 예약 상태를 롤백
            reserveTransaction.reserveTableRollback(tableReservationIds);
            // 결제 실패 알림 보내기
        }
    }

    @Transactional
    public void cancelReservation(Long reservationId, CancelReserveRequest request) {
        Reservation reservation = verifyReservation(reservationId, "해당 예약을 취소할 수 없습니다.");

        Identity identity = getIdentityInfo();
        long userId = identity.getId();

        List<TableTimeSlot> tableTimeSlotList = tableTimeSlotRepository.findAllById(request.getTimeSlotIdList());

        if (tableTimeSlotList.isEmpty()) throw new NotFoundException("취소할 타임슬롯이 존재하지 않습니다.");
        boolean slotVerification = tableTimeSlotList.stream()
                .allMatch(slot -> slot.getIsActive().equals(userId));

        if (!slotVerification) {
            throw new UnauthorizedException("해당 타임 슬롯은 고객님께서 예약한 것이 아닙니다.");
        }

        if (reservation.getStatus() == PAYMENT_CONFIRMED || reservation.getStatus() == USING_COMPLETED) {
            throw new BadRequestException("예약 확정 혹은 이용 완료한 예약건은 취소할 수 없습니다.");
        }

        LocalDateTime now = LocalDateTime.now();
        long minutesUntilReservation = ChronoUnit.MINUTES.between(now, reservation.getDateTime());
        Payment payment = paymentRepository.findByReservation(reservation);

        int refundAmount = getRefundAmount(payment, reservation, minutesUntilReservation);

        UserAccount userAccount = userAccountRepository.findByUserId(userId)
                .orElseThrow(() -> new NotFoundException("계좌가 없습니다."));

        userAccount.setMoney(userAccount.getMoney() + refundAmount);
        tableTimeSlotList.forEach(slot -> slot.setIsActive(0L));
    }

    private int getRefundAmount(Payment payment, Reservation reservation, long minutesUntilReservation) {
        int originalPrice = payment.getAmountPaid();
        int refundAmount;

        if (minutesUntilReservation <= 15) {
            refundAmount = 0; // 전액 차감
            reservation.setStatus(FIFTEEN_MINUTE_CANCELLATION);
        } else if (minutesUntilReservation <= 30) {
            refundAmount = (int) (originalPrice * 0.2); // 80% 차감
            reservation.setStatus(THIRTY_MINUTE_CANCELLATION);
        } else if (minutesUntilReservation <= 60) {
            refundAmount = (int) (originalPrice * 0.4); // 60% 차감
            reservation.setStatus(ONE_HOUR_CANCELLATION);
        } else if (minutesUntilReservation <= 12 * 60) {
            refundAmount = (int) (originalPrice * 0.6); // 40% 차감
            reservation.setStatus(SAME_DAY_CANCELLATION);
        } else {
            refundAmount = originalPrice; // 전액 환불
            reservation.setStatus(CANCEL_REQUESTED);
        }
        return refundAmount;
    }

    @Transactional
    public void reservationConfirmed(Long reservationId) {
        Reservation reservation = verifyReservation(reservationId, "해당 예약을 확정할 수 없습니다.");

        switch (reservation.getStatus()) {
            case PAYMENT_APPROVAL:
                throw new BadRequestException("아직 가게에서 승인하지 않았습니다.");
            case REJECTED:
                throw new BadRequestException("가게에서 예약을 거부하였기에 확정이 불가능합니다.");
            case CANCEL_REQUESTED,
                 SAME_DAY_CANCELLATION,
                 ONE_HOUR_CANCELLATION,
                 THIRTY_MINUTE_CANCELLATION,
                 FIFTEEN_MINUTE_CANCELLATION:
                throw new BadRequestException("예약 취소한 예약건은 예약 확정할 수 없습니다.");
            case UNAVAILABLE:
                throw new BadRequestException("이용불가한 예약건은 확정 수 없습니다.");
            case USING_COMPLETED:
                throw new BadRequestException("이용 완료한 예약건은 예약 확정할 수 없습니다.");
        }

        reservation.setStatus(PAYMENT_CONFIRMED);
    }

    @Transactional
    public void usingComplete(Long reservationId) {
        Reservation reservation = verifyReservation(reservationId, "해당 예약의 결제를 확정할 수 없습니다.");

        switch (reservation.getStatus()) {
            case PAYMENT_APPROVAL:
                throw new BadRequestException("아직 가게에서 승인하지 않았습니다.");
            case REJECTED:
                throw new BadRequestException("가게에서 예약을 거부하였기에 확정이 불가능합니다.");
            case CANCEL_REQUESTED,
                 SAME_DAY_CANCELLATION,
                 ONE_HOUR_CANCELLATION,
                 THIRTY_MINUTE_CANCELLATION,
                 FIFTEEN_MINUTE_CANCELLATION:
                throw new BadRequestException("예약 취소한 예약건은 예약 확정할 수 없습니다.");
            case UNAVAILABLE:
                throw new BadRequestException("이용불가한 예약건은 확정 수 없습니다.");
        }

        reservation.setStatus(USING_COMPLETED);
    }

    private Reservation verifyReservation(Long reservationId, String unAuthMessage) {
        Identity identity = getIdentityInfo();
        long userId = identity.getId();

        Reservation reservation = reserveRepository.findById(reservationId)
                .orElseThrow(() -> new BadRequestException("예약이 존재하지 않습니다."));

        if (!reservation.getUser().getId().equals(userId)) {
            throw new UnauthorizedException(unAuthMessage);
        }

        return reservation;
    }

    public ReserveDetailResponse getReserveDetail(Long reservationId) {
        checkUser();
        Long userId = getIdentityInfo().getId();

        // 1. 예약 정보 단건 조회 (내 예약인지 검증)
        Reservation reservation = reserveRepository.findByIdAndUserId(reservationId, userId)
                .orElseThrow(() -> new NotFoundException("해당 예약 내역을 찾을 수 없거나 접근 권한이 없습니다."));

        Store store = reservation.getStore();
        Payment payment = reservation.getPayment();

        // 2. 상태값 계산
        PaymentStatus paymentStatus = payment != null ? payment.getStatus() : null;
        String finalStatus = resolveDisplayStatus(reservation.getStatus(), paymentStatus);

        // 3. Reservation DTO 생성
        ReserveDetailResponse.ReservationInfoDto resDto = ReserveDetailResponse.ReservationInfoDto.builder()
                .reservationId(reservation.getId())
                .storeId(store.getId())
                .storeName(store.getName())
                .storeCategory(store.getMainCategory())
                .storePhoneNumber(store.getPhoneNumber())
                .dateTime(formatDateTime(reservation.getDateTime()))
                .occupiedTime(reservation.getOccupiedTime())
                .headCount(reservation.getHeadcount())
                .status(finalStatus)
                .statusReason(reservation.getStatusReason() != null ? reservation.getStatusReason() : "")
                .build();

        // 4. Payment DTO 생성
        ReserveDetailResponse.PaymentInfoDto payDto = null;
        if (payment != null) {
            payDto = ReserveDetailResponse.PaymentInfoDto.builder()
                    .paymentId(payment.getId())
                    .totalPaymentPrice(payment.getAmountPaid())
                    .dateTime(formatDateTime(payment.getCreatedAt()))
                    .status(finalStatus)
                    .build();
        }

        // 🌟 5. Menu DTO 리스트 생성 (ReserveMenu -> 실제 Menu 데이터 활용)
        List<ReserveDetailResponse.MenuInfoDto> menuList = reservation.getReserveMenus().stream()
                .map(reserveMenu -> {
                    Menu menu = reserveMenu.getMenu(); // ReserveMenu에서 실제 Menu 객체 꺼내기

                    // 🌟 할인된 최종 결제 금액 계산 로직
                    // 예: 20,000원 메뉴에 10% 할인이면 -> 20,000 * (100 - 10) / 100 = 18,000원
                    int calculatedPaymentPrice = menu.getPrice() * (100 - menu.getDiscountPercent()) / 100;

                    return ReserveDetailResponse.MenuInfoDto.builder()
                            .menuId(menu.getId())
                            .imgName(menu.getImgName()) // Menu 엔티티 필드명에 맞게 수정 필요 시 수정
                            .imgPath(menu.getImgPath())
                            .dishCategory(menu.getDishCategory())
                            .classification(menu.getClassification())
                            .name(menu.getName())
                            .price(menu.getPrice())
                            .paymentPrice(calculatedPaymentPrice)
                            .signatureDish(menu.getSignatureDish())
                            .recommendedDish(menu.getRecommendedDish())
                            .timeAttack(menu.getTimeAttack())
                            .discountPercent(menu.getDiscountPercent())
                            .timeLimit(menu.getTimeLimit())
                            .build();
                }).collect(Collectors.toList());

        return new ReserveDetailResponse(resDto, payDto, menuList);
    }

    @Transactional
    public void deleteReservationHistory(Long reservationId) {
        checkUser();
        Long userId = getIdentityInfo().getId();

        try{
            Reservation reservation = reserveRepository.findByIdAndUserId(reservationId, userId)
                    .orElseThrow(()->new NotFoundException("해당 예약 내역을 찾을 수 없습니다."));

            //이미 삭제된 내역인지 방어 로직
            if (reservation.getUserDelete()) {
                throw new IllegalStateException("이미 삭제된 내역입니다.");
            }

            //엔티티 상태 변경
            reservation.deleteByUser();

        } catch (Exception e) {
            throw new IllegalStateException("결제내역 삭제에 실패하였습니다.");
        }
    }

    // 상태 변환 로직
    private String resolveDisplayStatus(ReservationStatus resStatus, PaymentStatus payStatus) {
        if (resStatus == null || payStatus == null) return "상태 불명";

        if (resStatus == ReservationStatus.CANCEL_REQUESTED && payStatus == PaymentStatus.REFUND_COMPLETED) return "환불완료";
        if (resStatus == ReservationStatus.APPROVED && payStatus == PaymentStatus.SETTLEMENT_WAITING) return "결제완료";
        if (resStatus == ReservationStatus.REJECTED && payStatus == PaymentStatus.REFUND_COMPLETED) return "환불완료";
        if (resStatus == ReservationStatus.REJECTED && payStatus == PaymentStatus.SETTLEMENT_WAITING) return "예약 거절됨";
        if (resStatus == ReservationStatus.PAYMENT_CONFIRMED && payStatus == PaymentStatus.SETTLEMENT_WAITING) return "결제확정";
        if (resStatus == ReservationStatus.UNAVAILABLE && payStatus == PaymentStatus.SETTLEMENT_WAITING) return "이용불가";
        if (resStatus == ReservationStatus.UNAVAILABLE && payStatus == PaymentStatus.REFUND_COMPLETED) return "환불완료";
        if (resStatus == ReservationStatus.USING_COMPLETED &&
                (payStatus == PaymentStatus.SETTLEMENT_WAITING || payStatus == PaymentStatus.SETTLEMENT_COMPLETED)) return "이용완료";

        return "상태 불명";
    }

    private String formatDateTime(LocalDateTime dateTime) {
        if (dateTime == null) return "";
        return dateTime.format(DateTimeFormatter.ofPattern("yyyy.MM.dd.HH:mm"));
    }
}

