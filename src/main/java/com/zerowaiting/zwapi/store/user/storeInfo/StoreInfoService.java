package com.zerowaiting.zwapi.store.user.storeInfo;

import com.zerowaiting.zwapi.global.enums.ReservationStatus;
import com.zerowaiting.zwapi.reservation.shared.domain.Reservation;
import com.zerowaiting.zwapi.reservation.user.reserve.ReserveRepository;
import com.zerowaiting.zwapi.store.manager.openingTimeMgmt.OpeningHourMgmtRepository;
import com.zerowaiting.zwapi.store.manager.storeMgmt.domain.Store;
import com.zerowaiting.zwapi.store.manager.storeMgmt.domain.StoreAmenity;
import com.zerowaiting.zwapi.store.manager.storeMgmt.domain.StoreDiscountEvent;
import com.zerowaiting.zwapi.store.manager.storeMgmt.domain.StoreThumbnail;
import com.zerowaiting.zwapi.store.manager.storeMgmt.infrastructures.*;
import com.zerowaiting.zwapi.store.shared.table.StoreTableRepository;
import com.zerowaiting.zwapi.store.shared.table.domain.StoreTable;
import com.zerowaiting.zwapi.store.user.storeInfo.dto.*;
import com.zerowaiting.zwapi.store.user.wish.WishStoreRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PathVariable;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import static com.zerowaiting.zwapi.global.util.identity.CheckRole.checkUser;
import static com.zerowaiting.zwapi.global.util.identity.IdentityGetterUtil.getIdentityInfo;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class StoreInfoService {
    private final StoreRepository storeRepository;
    private final StoreThumbnailRepository storeThumbnailRepository;
    private final StoreAmenityRepository storeAmenityRepository;
    private final OpeningHourMgmtRepository openingHourMgmtRepository;
    private final WishStoreRepository wishStoreRepository;
    private final StoreEventRepository storeEventRepository;
    private final StorePaymentMethodRepository storePaymentMethodRepository;
    private final StoreTableRepository storeTableRepository;
    private final ReserveRepository reserveRepository;

    public StoreInfoHomeResponse getStoreInfoHome(Long storeId) {
        checkUser();
        Long userId = getIdentityInfo().getId();

        Store store = storeRepository.findById(storeId)
                .orElseThrow(() -> new IllegalArgumentException("가게정보 불러오기에 실패하였습니다."));

        List<String> thumbnails = storeThumbnailRepository.findByStoreIdOrderByImgOrderAsc(storeId)
                .stream()
                .map(StoreThumbnail::getImgPath)
                .collect(Collectors.toList());

        List<String> amenities = storeAmenityRepository.findByStoreId(storeId)
                .stream()
                .map(StoreAmenity::getAmenity)
                .collect(Collectors.toList());

        List<OpeningTimeDto> openingTimes = openingHourMgmtRepository.findByStoreId(storeId).stream()
                .map(ot -> OpeningTimeDto.builder()
                        // DayOfWeek(MONDAY)를 3글자(MON)로 잘라서 명세서 형태 맞춤
                        .day(ot.getDayOfWeek().name().substring(0, 3))
                        .openTime(ot.getOpenTime() != null ? ot.getOpenTime().toString() : null)
                        .closeTime(ot.getCloseTime() != null ? ot.getCloseTime().toString() : null)
                        .breakStartTime(ot.getBreakStart() != null ? ot.getBreakStart().toString() : null)
                        .breakEndTime(ot.getBreakEnd() != null ? ot.getBreakEnd().toString() : null)
                        .lastOrder(ot.getLastOrderTime() != null ? ot.getLastOrderTime().toString() : null)
                        .build())
                .collect(Collectors.toList());

        boolean isDibs = wishStoreRepository.existsByStore_IdAndUser_id(storeId, userId);
        int dibsCount = wishStoreRepository.countByStoreId(storeId);

        // 타임어택 기능 연동 필요(미구현)
        boolean isTimeAttack = false;

        StoreDto storeInfo = StoreDto.builder()
                .storeId(store.getId())
                .name(store.getName())
                .isTimeAttack(isTimeAttack)
                .isDibs(isDibs)
                .dibsCount(dibsCount)
                .category(store.getCategory())
                .intro(store.getIntro())
                .discountEvent(store.getDiscountEvent())
                .address(store.getAddress())
                .addressDetail(store.getAddressDetail())
                .phoneNumber(store.getPhoneNumber())
                .openingTime(openingTimes)
                .amenities(amenities)
                .build();

        return new StoreInfoHomeResponse(thumbnails, storeInfo);
    }


    public DiscountEventResponse getDiscountEvent(Long storeId) {
        checkUser();

        if (!storeRepository.existsById(storeId)) {
            throw new IllegalArgumentException("가게정보 불러오기에 실패하였습니다.");
        }

        List<StoreDiscountEvent> events = storeEventRepository.findByStoreId(storeId);

        // 4. Entity -> DTO 변환
        List<DiscountEventDto> eventDtos = events.stream()
                .map(event -> DiscountEventDto.builder()
                        .discountEventId(event.getId())
                        .title(event.getTitle())
                        .text(event.getText())
                        .build())
                .collect(Collectors.toList());

        return new DiscountEventResponse(eventDtos);
    }

    public StoreInfoResponse getStoreInfo(Long storeId) {
        checkUser();

        Store store = storeRepository.findById(storeId)
                .orElseThrow(()->new IllegalArgumentException("가게 정보 불러오기에 실패하였습니다."));

        //영업시간 매핑
        List<OpeningTimeDto> openingTimes = openingHourMgmtRepository.findByStoreId(storeId).stream()
                .map(ot -> OpeningTimeDto.builder()
                        // DayOfWeek(MONDAY)를 3글자(MON)로 잘라서 명세서 형태 맞춤
                        .day(ot.getDayOfWeek().name().substring(0, 3))
                        .openTime(ot.getOpenTime() != null ? ot.getOpenTime().toString() : null)
                        .closeTime(ot.getCloseTime() != null ? ot.getCloseTime().toString() : null)
                        .breakStartTime(ot.getBreakStart() != null ? ot.getBreakStart().toString() : null)
                        .breakEndTime(ot.getBreakEnd() != null ? ot.getBreakEnd().toString() : null)
                        .lastOrder(ot.getLastOrderTime() != null ? ot.getLastOrderTime().toString() : null)
                        .build())
                .collect(Collectors.toList());

        //결제수단 매핑
        List<StoreInfoResponse.PaymentMethodDto> paymentMethods = storePaymentMethodRepository.findByStoreId(storeId).stream()
                .map(pm -> StoreInfoResponse.PaymentMethodDto.builder()
                        .paymentMethodId(pm.getId())
                        .paymentMethod(pm.getPaymentMethod())
                        .build())
                .collect(Collectors.toList());

        //편의시설 매핑
        List<StoreInfoResponse.AmenityDto> amenities = storeAmenityRepository.findByStoreId(storeId).stream()
                .map(a -> StoreInfoResponse.AmenityDto.builder()
                        .amenityId(a.getId())
                        .amenity(a.getAmenity())
                        .build())
                .collect(Collectors.toList());

        //응답 객체 조립 및 반환
        return StoreInfoResponse.builder()
                .storeId(store.getId())
                .address(store.getAddress())
                .addressDetail(store.getAddressDetail())
                .intro(store.getIntro())
                .phoneNumber(store.getPhoneNumber())
                .note(store.getNote())
                .closeDate(store.getCloseDate())
                .isActive(store.getIsActive())
                .openingTime(openingTimes)
                .paymentMethods(paymentMethods)
                .amenities(amenities)
                .build();
    }

    public AvailableTableTimeTodayResponse getAvailableTableTimeToday(@PathVariable Long storeId) {
        checkUser();

        try{
            Store store = storeRepository.findById(storeId)
                    .orElseThrow(() -> new IllegalArgumentException("해당 가게를 찾을 수 없습니다."));

            // 1. 해당 가게의 모든 테이블 조회
            List<StoreTable> tables = storeTableRepository.findByStoreId(storeId);
            List<AvailableTableTimeDto> storeTableDtos = new ArrayList<>();

            // 2. '오늘'의 시작과 끝 시간 설정 (00:00:00 ~ 23:59:59)
            LocalDate today = LocalDate.now();
            LocalDateTime startOfToday = today.atStartOfDay();
            LocalDateTime endOfToday = today.atTime(23, 59, 59);

            // 3. 테이블을 잡아먹는(차단하는) 예약 상태 리스트 정의
            List<ReservationStatus> blockingStatuses = List.of(
                    ReservationStatus.APPROVED,
                    ReservationStatus.PAYMENT_CONFIRMED,
                    ReservationStatus.USING_COMPLETED
            );

            for (StoreTable table : tables) {
                // 4. DB에서 이 테이블의 오늘 예약 내역만 실시간 조회
                List<Reservation> todayReservations = reserveRepository.findByTableIdAndDateTimeBetweenAndStatusIn(
                        table.getId(), startOfToday, endOfToday, blockingStatuses
                );

                // 5. 타임 슬롯 생성 및 마킹 (예: 09:00 ~ 22:00까지 30분 단위)
                List<AvailableTimeDto> timeDtos = new ArrayList<>();
                LocalTime slotTime = LocalTime.of(9, 0);  // 오픈 시간 (가변적이라면 가게 설정값 연동 가능)
                LocalTime closingTime = LocalTime.of(22, 0); // 마감 시간

                while (!slotTime.isAfter(closingTime)) {
                    LocalDateTime currentSlotDateTime = today.atTime(slotTime);
                    boolean isAvailable = true;

                    // 6. 현재 시간 슬롯이 기존 예약의 [시작시간 ~ 종료시간] 사이에 끼어있는지 검사
                    for (Reservation res : todayReservations) {
                        LocalDateTime resStart = res.getDateTime();
                        LocalDateTime resEnd = resStart.plusMinutes(res.getOccupiedTime()); // 시작시간 + 이용시간

                        // 현재 슬롯 시간이 예약 시작 시간 이후이고, 종료 시간 이전이라면 (중복 선점됨)
                        if ((currentSlotDateTime.isEqual(resStart) || currentSlotDateTime.isAfter(resStart))
                                && currentSlotDateTime.isBefore(resEnd)) {
                            isAvailable = false; // 예약 불가 마킹
                            break;
                        }
                    }

                    timeDtos.add(new AvailableTimeDto(
                            slotTime.format(DateTimeFormatter.ofPattern("HH:mm")),
                            isAvailable
                    ));

                    slotTime = slotTime.plusMinutes(30); // 30분 단위로 다음 슬롯 이동
                }

                // 7. 당일 예약 가능한 시간대가 하나라도 있는지 계산
                boolean hasAvailableTime = timeDtos.stream().anyMatch(AvailableTimeDto::getAvailable);
                boolean finalIsActive = table.getIsActive() && hasAvailableTime;

                // DTO 조립
                AvailableTableTimeDto tableDto = AvailableTableTimeDto.builder()
                        .tableId(table.getId())
                        .tableNumber(table.getTableNumber())
                        .tableName(table.getTableName() != null ? table.getTableName() : "")
                        .coordinates(AvailableTableTimeDto.CoordinatesDto.builder()
                                .start(new AvailableTableTimeDto.PointDto(table.getStartX(), table.getStartY()))
                                .end(new AvailableTableTimeDto.PointDto(table.getEndX(), table.getEndY()))
                                .build())
                        .tableCapacity(table.getTableCapacity())
                        .isActive(finalIsActive)
                        .availableTime(timeDtos)
                        .build();

                storeTableDtos.add(tableDto);
            }

            return new AvailableTableTimeTodayResponse(storeTableDtos);
        }catch (IllegalArgumentException e) {
            throw e;
        } catch (Exception e) {
            throw new IllegalArgumentException("금일 예약 가능한 테이블 및 시간대 불러오기에 실패하였습니다.");
        }
    }
}
