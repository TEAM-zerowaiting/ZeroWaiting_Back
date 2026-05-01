package com.zerowaiting.zwapi.reservation.user.reserve;

import com.zerowaiting.zwapi.global.exception.BadRequestException;
import com.zerowaiting.zwapi.global.exception.NotFoundException;
import com.zerowaiting.zwapi.payment.user.PaymentRepository;
import com.zerowaiting.zwapi.store.manager.tableMgmt.dto.TableReservationRepository;
import com.zerowaiting.zwapi.store.shared.table.domain.StoreTableReservation;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReserveTransaction {
    private final ReserveRepository reserveRepository;
    private final PaymentRepository paymentRepository;
    private final TableReservationRepository tableReservationRepository;

    @Transactional
    public List<Long> checkAndReserveTable(Long userId, Long storeId, Integer occupiedTime, Long reservingTimeSlotId) {
        double slotCountDouble = Math.ceil((double) occupiedTime / 30);
        int slotCount = (int) slotCountDouble;
        StoreTableReservation tableReservation = tableReservationRepository.findById(reservingTimeSlotId)
                .orElseThrow(() -> new NotFoundException("예약 가능한 시간이 없습니다."));

        if (!storeId.equals(tableReservation.getStoreTable().getStore().getId()))
            throw new BadRequestException("잘못된 입력입니다.");

        LocalDateTime startTime = tableReservation.getDateTime();
        LocalDateTime endTime = startTime.plusMinutes(30L * slotCount);

        List<StoreTableReservation> tableReservationList = tableReservationRepository
                .findByTableIdAndDateTimeBetween(tableReservation.getStoreTable().getId(), startTime, endTime);

        if (tableReservationList.size() < (slotCount))
            throw new BadRequestException("해당 테이블은 해당 시간만큼 예약할 수 없습니다.");

        boolean hasNonZero = tableReservationList.stream().anyMatch(
                etr -> etr.getIsActive() != 0);
        if (hasNonZero) throw new BadRequestException("해당 테이블은 해당 시간만큼 예약할 수 없습니다.");
        else {
            tableReservationList.forEach(etr -> etr.setIsActive(userId));
        }

        return tableReservationList.stream()
                .map(StoreTableReservation::getId)
                .toList();
    }

    @Transactional
    public void createReservationAndPayment() {

    }

    @Transactional
    public void reserveTableRollback(List<Long> rollbackIds) {
        List<StoreTableReservation> rollbackReservations = tableReservationRepository.findAllById(rollbackIds);

        boolean hasZero = rollbackReservations.stream().anyMatch(
                etr -> etr.getIsActive() == 0);

        if (hasZero) throw new BadRequestException("잘못된 입력값입니다.");
        else {
            rollbackReservations.forEach(etr -> etr.setIsActive(0L));
        }
    }
}
