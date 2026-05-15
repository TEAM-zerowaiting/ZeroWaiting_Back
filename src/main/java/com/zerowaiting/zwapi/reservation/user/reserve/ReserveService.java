package com.zerowaiting.zwapi.reservation.user.reserve;

import com.zerowaiting.zwapi.global.enums.PaymentStatus;
import com.zerowaiting.zwapi.global.enums.ReservationStatus;
import com.zerowaiting.zwapi.global.exception.NotFoundException;
import com.zerowaiting.zwapi.payment.user.Payment;
import com.zerowaiting.zwapi.reservation.shared.domain.Reservation;
import com.zerowaiting.zwapi.reservation.shared.domain.ReserveMenu;
import com.zerowaiting.zwapi.reservation.user.reserve.dto.ReserveDetailResponse;
import com.zerowaiting.zwapi.store.manager.storeMgmt.domain.Store;
import com.zerowaiting.zwapi.store.shared.menu.domain.Menu; // Menu 임포트 필요
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

import static com.zerowaiting.zwapi.global.util.identity.CheckRole.checkUser;
import static com.zerowaiting.zwapi.global.util.identity.IdentityGetterUtil.getIdentityInfo;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ReserveService {
    private final ReserveRepository reserveRepository;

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
                .storeCategory(store.getCategory())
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
