package com.zerowaiting.zwapi.reservation.user.reserve;

import com.zerowaiting.zwapi.global.exception.BadRequestException;
import com.zerowaiting.zwapi.global.exception.NotFoundException;
import com.zerowaiting.zwapi.global.scheduler.timeslot.TableTimeSlotId;
import com.zerowaiting.zwapi.member.user.shared.domain.User;
import com.zerowaiting.zwapi.member.user.shared.infrasturctures.UserRepository;
import com.zerowaiting.zwapi.member.user.zeropay.domain.UserAccount;
import com.zerowaiting.zwapi.member.user.zeropay.domain.UserAccountRepository;
import com.zerowaiting.zwapi.payment.user.Payment;
import com.zerowaiting.zwapi.payment.user.PaymentRepository;
import com.zerowaiting.zwapi.reservation.shared.domain.Reservation;
import com.zerowaiting.zwapi.reservation.shared.domain.ReserveMenu;
import com.zerowaiting.zwapi.reservation.shared.domain.ReserveMenuRepository;
import com.zerowaiting.zwapi.reservation.user.reserve.dto.ReserveTryerRequest;
import com.zerowaiting.zwapi.store.manager.storeMgmt.domain.Store;
import com.zerowaiting.zwapi.store.manager.storeMgmt.infrastructures.StoreRepository;
import com.zerowaiting.zwapi.store.shared.menu.domain.Menu;
import com.zerowaiting.zwapi.store.shared.table.infrastructure.TableTimeSlotRepository;
import com.zerowaiting.zwapi.global.scheduler.timeslot.TableTimeSlot;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

import static com.zerowaiting.zwapi.global.enums.ReservationStatus.PAYMENT_APPROVAL;

@Service
@RequiredArgsConstructor
public class ReserveTransaction {
    private final ReserveRepository reserveRepository;
    private final PaymentRepository paymentRepository;
    private final TableTimeSlotRepository timeSlotRepository;
    private final UserAccountRepository userAccountRepository;
    private final StoreRepository storeRepository;
    private final UserRepository userRepository;
    private final ReserveMenuRepository reserveMenuRepository;

    @Transactional
    public List<TableTimeSlotId> checkAndReserveTable(Long userId, Long storeId, Integer occupiedTime, TableTimeSlotId reservingTimeSlotId) {
        double slotCountDouble = Math.ceil((double) occupiedTime / 30);
        int slotCount = (int) slotCountDouble;
        TableTimeSlot tableReservation = timeSlotRepository.findById(reservingTimeSlotId)
                .orElseThrow(() -> new NotFoundException("예약 가능한 시간이 없습니다."));

        if (!storeId.equals(tableReservation.getStoreTable().getStore().getId()))
            throw new BadRequestException("잘못된 입력입니다.");

        LocalDateTime startTime = tableReservation.getId().getDateTime();
        LocalDateTime endTime = startTime.plusMinutes(30L * slotCount);

        List<TableTimeSlot> tableReservationList = timeSlotRepository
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
                .map(TableTimeSlot::getId)
                .toList();
    }

    @Transactional
    public void createReservationAndPayment(ReserveTryerRequest request, Long userId, int totalPrice, List<Menu> menuList) {
        UserAccount userAccount = userAccountRepository.findByUserId(userId)
                .orElseThrow(() -> new NotFoundException("계좌가 존재하지 않습니다."));

        userAccount.setMoney(userAccount.getMoney() - totalPrice);
        TableTimeSlot timeSlot = timeSlotRepository.findById(request.getReservingTimeSlotId())
                .orElseThrow(() -> new NotFoundException("타임슬롯이 없습니다."));
        Store store = storeRepository.findById(request.getStoreId())
                .orElseThrow(() -> new NotFoundException("예약하려는 가게가 없습니다."));
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("회원님의 정보가 없습니다."));


        Reservation reservation = Reservation.builder()
                .store(store)
                .user(user)
                .tableId(request.getReservingTimeSlotId().getStoreTableId())  // 추가
                .dateTime(timeSlot.getId().getDateTime())
                .occupiedTime(request.getOccupiedTime())
                .headcount(request.getHeadCount())
                .status(PAYMENT_APPROVAL)
                .build();

        Reservation savedReservation = reserveRepository.save(reservation);

        List<ReserveMenu> reserveMenuList = menuList.stream()
                .map(requestMenu -> ReserveMenu.builder()
                .reservation(reservation)
                .menu(requestMenu)
                .build())
                .toList();

        reserveMenuRepository.saveAll(reserveMenuList);

        Payment payment = Payment.builder()
                .reservation(savedReservation)
                .amountPaid(totalPrice)
                .build();

        paymentRepository.save(payment);
    }

    @Transactional
    public void reserveTableRollback(List<TableTimeSlotId> rollbackIds) {
        List<TableTimeSlot> rollbackReservations = timeSlotRepository.findAllById(rollbackIds);

        boolean hasZero = rollbackReservations.stream().anyMatch(
                etr -> etr.getIsActive() == 0);

        if (hasZero) throw new BadRequestException("잘못된 입력값입니다.");
        else {
            rollbackReservations.forEach(etr -> etr.setIsActive(0L));
        }
    }
}
