package com.zerowaiting.zwapi.reservation.user.myTable;

import com.zerowaiting.zwapi.global.enums.ReservationStatus;
import com.zerowaiting.zwapi.global.exception.NotFoundException;
import com.zerowaiting.zwapi.member.user.shared.domain.User;
import com.zerowaiting.zwapi.reservation.shared.domain.Reservation;
import com.zerowaiting.zwapi.reservation.user.myTable.dto.MyTableDataResponse;
import com.zerowaiting.zwapi.reservation.user.myTable.dto.ProfileDto;
import com.zerowaiting.zwapi.reservation.user.myTable.dto.ReservationDto;
import com.zerowaiting.zwapi.reservation.user.myTable.dto.ReserveMenuDto;
import com.zerowaiting.zwapi.store.shared.table.domain.StoreTable;
import com.zerowaiting.zwapi.store.shared.table.infrastructure.StoreTableRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

import static com.zerowaiting.zwapi.global.util.identity.CheckRole.checkUser;
import static com.zerowaiting.zwapi.global.util.identity.IdentityGetterUtil.getIdentityInfo;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MyTableService {
    private final MyTableRepository myTableRepository;
    private final StoreTableRepository storeTableRepository;

    public MyTableDataResponse getMyCurrentTable() {
        checkUser();
        Long userId = getIdentityInfo().getId();

        //1.나의 현재 예약(이용중인상태) 조회
        Optional<Reservation> reservationOpt = myTableRepository
                .findTopByUserIdAndStatusOrderByDateTimeDesc(userId, ReservationStatus.PAYMENT_CONFIRMED);

        if (reservationOpt.isEmpty()) {
            return MyTableDataResponse.builder()
                    .profile(null)
                    .reservation(null)
                    .menu(List.of())     // '빈 리스트'
                    .build();
        }

        Reservation currentReservation = reservationOpt.get();
        User user = currentReservation.getUser();
        var store = currentReservation.getStore();

        StoreTable storeTable = storeTableRepository.findById(currentReservation.getTableId())
                .orElseThrow(() -> new NotFoundException("테이블 정보가 없습니다."));

        //날짜/시간 포맷팅
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("MM-dd(E)", Locale.KOREAN);
        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("a hh:mm", Locale.KOREAN);

        String formattedDate = currentReservation.getDateTime().format(dateFormatter);
        String formattedTime = currentReservation.getDateTime().format(timeFormatter);

        //3.메뉴 리스트 조회
        List<ReserveMenuDto> menuList = List.of();
        int calculatedTotalPrice = 0;   //메뉴들의 payment 합계로직 필요

        //각각 분리된 DTO조립
        ProfileDto profileDto = ProfileDto.builder()
                .imgName(user.getImgName())
                .imgPath(user.getImgPath())
                .nickName(user.getNickname())
                .build();

        ReservationDto reservationDto = ReservationDto.builder()
                .storeName(store.getName())
                .storeCategory(store.getMainCategory())
                .date(formattedDate)
                .time(formattedTime)
                .tableNumber(storeTable.getTableNumber())
                .occupiedTime(currentReservation.getOccupiedTime())
                .headCount(currentReservation.getHeadcount())
                .totalPrice(calculatedTotalPrice)
                .build();

        return MyTableDataResponse.builder()
                .profile(profileDto)
                .reservation(reservationDto)
                .menu(menuList)
                .build();
    }
}
