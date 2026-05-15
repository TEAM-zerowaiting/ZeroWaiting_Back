package com.zerowaiting.zwapi.reservation.user.reserve;

import com.zerowaiting.zwapi.global.exception.BadRequestException;
import com.zerowaiting.zwapi.global.exception.NotFoundException;
import com.zerowaiting.zwapi.global.exception.UnauthorizedException;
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
import com.zerowaiting.zwapi.store.shared.table.domain.TableTimeSlot;
import com.zerowaiting.zwapi.store.shared.table.infrastructure.TableTimeSlotRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

import static com.zerowaiting.zwapi.global.enums.ReservationStatus.*;
import static com.zerowaiting.zwapi.global.util.identity.IdentityGetterUtil.getIdentityInfo;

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
        List<Long> tableReservationIds = reserveTransaction.checkAndReserveTable(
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
}

