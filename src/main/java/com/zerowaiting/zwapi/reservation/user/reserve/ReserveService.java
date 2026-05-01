package com.zerowaiting.zwapi.reservation.user.reserve;

import com.zerowaiting.zwapi.global.exception.BadRequestException;
import com.zerowaiting.zwapi.global.exception.NotFoundException;
import com.zerowaiting.zwapi.global.util.identity.Identity;
import com.zerowaiting.zwapi.payment.user.PaymentRepository;
import com.zerowaiting.zwapi.reservation.user.reserve.dto.ReserveTryerRequest;
import com.zerowaiting.zwapi.store.manager.tableMgmt.dto.TableReservationRepository;
import com.zerowaiting.zwapi.store.shared.table.domain.StoreTableReservation;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

import static com.zerowaiting.zwapi.global.util.identity.IdentityGetterUtil.getIdentityInfo;

@Service
@RequiredArgsConstructor
public class ReserveService {
    private final ReserveRepository reserveRepository;
    private final PaymentRepository paymentRepository;
    private final ReserveTransaction reserveTransaction;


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

        // pg 결제


        if (pg) {
            // Transaction2
            // 결제에 성공했다면 예약 레코드 및 결제 레코드 생성
            reserveTransaction.createReservationAndPayment();
            // 결제 성공 알림 보내기
        } else {
            // Transaction3
            // 결제에 실패했다면 선택한 테이블의 예약 상태를 롤백
            reserveTransaction.reserveTableRollback(tableReservationIds);
            // 결제 실패 알림 보내기
        }
    }
}
