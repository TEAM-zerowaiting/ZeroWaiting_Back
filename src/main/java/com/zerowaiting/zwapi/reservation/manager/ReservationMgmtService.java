package com.zerowaiting.zwapi.reservation.manager;

import com.zerowaiting.zwapi.global.enums.RoleType;
import com.zerowaiting.zwapi.global.exception.NotFoundException;
import com.zerowaiting.zwapi.global.exception.UnauthorizedException;
import com.zerowaiting.zwapi.global.util.identity.Identity;
import com.zerowaiting.zwapi.reservation.manager.dto.ReservationResponse;
import com.zerowaiting.zwapi.reservation.shared.domain.Reservation;
import com.zerowaiting.zwapi.reservation.shared.domain.ReservationStatus;
import com.zerowaiting.zwapi.store.manager.storeMgmt.domain.Store;
import com.zerowaiting.zwapi.store.manager.storeMgmt.infrastructures.StoreRepository;
import com.zerowaiting.zwapi.store.shared.menu.dto.Menu;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

import static com.zerowaiting.zwapi.global.util.identity.IdentityGetterUtil.getIdentityInfo;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ReservationMgmtService {
    private final ReservationMgmtRepository reservationMgmtRepository;
    private final StoreRepository storeRepository;

    public List<ReservationResponse> getReservationsForManager(Long storeId) {
        checkAuthorizationByStoreId(storeId);

        return reservationMgmtRepository.findAllByStore_IdOrderByCreatedAtDesc(storeId)
                .stream()
                .map(ReservationResponse::fromEntity)
                .collect(Collectors.toList());
    }

    //예약 승인
    @Transactional
    public void approveReservation(Long reservationId) {
        //예약 내역 조회
        Reservation reservation = checkAuthorizationByReservationId(reservationId);

        //상태 검증
        if(reservation.getStatus() != ReservationStatus.PAYMENT_APPROVAL){
            throw new IllegalStateException("승인대기(PAYMENT_APPROVAL) 상태의 예약만 승인할 수 있습니다.");
        }

        //상태 변경(더티 체킹으로 인해 트랜잭션 종료시 DB에 자동 반영)
        reservation.updateStatus(ReservationStatus.APPROVED,"사장님이 예약을 승인했습니다.");


         // 알림 전송 로직 필요
    }

    //예약 거절
    @Transactional
    public void rejectReservation(Long reservationId, String reason) {
        Reservation reservation = checkAuthorizationByReservationId(reservationId);

        //이미 승인됐거나 취소된 예약은 거절할 수 없도록 방어 로직
        if(reservation.getStatus() != ReservationStatus.PAYMENT_APPROVAL){
            throw new IllegalStateException("승인 대기(PAYMENT_APPROVAL) 상태의 예약만 거절할 수 있습니다.");
        }

        //상태 변경, 입력받은 거절 사유 넣음
        reservation.updateStatus(ReservationStatus.REJECTED,reason);

        // 알림 전송 로직 필요
    }

    private Store checkRole() {
        Identity identity = getIdentityInfo();

        if (!identity.getRole().equals(RoleType.ROLE_MANAGER))
            throw new UnauthorizedException("권한이 없습니다.");

        return storeRepository.findByManagerId(identity.getId())
                .orElseThrow(() -> new NotFoundException("등록된 가게가 없습니다."));
    }

    private void checkAuthorizationByStoreId(Long storeId) {
        Store store = checkRole();

        if (!store.getId().equals(storeId))
            throw new UnauthorizedException("해당 가게 관리에 대한 권한이 없습니다.");
    }

    private Reservation checkAuthorizationByReservationId(Long reservationId) {
        Store store = checkRole();

        Reservation reservation = reservationMgmtRepository.findById(reservationId)
                .orElseThrow(() -> new NotFoundException("메뉴가 존재하지 않습니다."));

        if (!store.equals(reservation.getStore()))
            throw new UnauthorizedException("해당 가게 관리에 대한 권한이 없습니다.");

        return reservation;
    }
}
