package com.zerowaiting.zwapi.reservation.manager;

import com.zerowaiting.zwapi.global.enums.ReservationStatus;
import com.zerowaiting.zwapi.global.exception.NotFoundException;
import com.zerowaiting.zwapi.global.exception.UnauthorizedException;
import com.zerowaiting.zwapi.member.user.shared.domain.User;
import com.zerowaiting.zwapi.reservation.manager.dto.*;
import com.zerowaiting.zwapi.reservation.shared.domain.Reservation;
import com.zerowaiting.zwapi.store.manager.storeMgmt.domain.Store;
import com.zerowaiting.zwapi.store.manager.storeMgmt.infrastructures.StoreRepository;
import com.zerowaiting.zwapi.store.manager.utils.StoreFinder;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.stream.Collectors;
import static com.zerowaiting.zwapi.global.util.identity.CheckRole.checkManager;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ReservationMgmtService {
    private final ReservationMgmtRepository reservationMgmtRepository;
    private final StoreFinder storeFinder;
    private final ModelMapper modelMapper;

    public List<ReservationResponse> getReservationsForManager(Long storeId) {
        checkManager();
        storeFinder.checkAuthorizationByStoreId(storeId);

        List<Reservation> reservations = reservationMgmtRepository.findAllByStore_IdOrderByCreatedAtDesc(storeId);
        return reservations.stream()
                .map(this::convertToResponseDto)
                .collect(Collectors.toList());
    }

    //예약 승인
    @Transactional
    public void approveReservation(Long reservationId) {
        //예약 내역 조회
        Reservation reservation = checkAuthorizationByReservationId(reservationId);

        //상태 검증
        if(reservation.getStatus() != ReservationStatus.PAYMENT_APPROVAL){
            throw new IllegalStateException("예약 승인에 실패하였습니다.");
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
            throw new IllegalStateException("예약 거절을 실패하였습니다.");
        }

        //상태 변경, 입력받은 거절 사유 넣음
        reservation.updateStatus(ReservationStatus.REJECTED,reason);

        // 알림 전송 로직 필요
    }

    // 권한 검증
    private Reservation checkAuthorizationByReservationId(Long reservationId) {
        checkManager();
        Store store = storeFinder.getStoreByManagerId();

        Reservation reservation = reservationMgmtRepository.findById(reservationId)
                .orElseThrow(() -> new NotFoundException("예약이 존재하지 않습니다."));

        if (!store.equals(reservation.getStore()))
            throw new UnauthorizedException("해당 가게 관리에 대한 권한이 없습니다.");

        return reservation;
    }

    private ReservationResponse convertToResponseDto(Reservation reservation) {
        //User 정보 조립
        User user = reservation.getUser();
        UserDto userDto = UserDto.builder()
                .userId(user.getId())
                .nickname(user.getNickname())
                .phoneNumber(user.getPhoneNumber())
                .build();

        //테이블 정보 조립
        TableDto tableDto = modelMapper.map(reservation.getTableId(), TableDto.class);

        //Menu 리스트 조립
        List<MenuDto> menuDtos = null;
        if (reservation.getReserveMenus() != null && !reservation.getReserveMenus().isEmpty()) {
            menuDtos = reservation.getReserveMenus().stream()
                    .map(reserveMenu -> {
                        MenuDto menuDto = modelMapper.map(reserveMenu.getMenu(), MenuDto.class);
                        menuDto.setReserveMenuId(reserveMenu.getId());
                        return menuDto;
                    })
                    .collect(Collectors.toList());
        }

        //payment 정보 조립
        PaymentDto paymentDto = null;
        if (reservation.getPayment() != null) {
            paymentDto = modelMapper.map(reservation.getPayment(), PaymentDto.class);
        }

        //Info (예약 기본 정보) 조립
        InfoDto infoDto = modelMapper.map(reservation, InfoDto.class);

        return ReservationResponse.builder()
                .reservationId(reservation.getId())
                .user(userDto)
                .table(tableDto)
                .menu(menuDtos)
                .payment(paymentDto)
                .info(infoDto)
                .build();
    }
}
