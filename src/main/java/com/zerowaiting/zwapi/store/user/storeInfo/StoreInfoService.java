package com.zerowaiting.zwapi.store.user.storeInfo;

import com.zerowaiting.zwapi.store.manager.menuMgmt.MenuRepository;
import com.zerowaiting.zwapi.store.manager.openingTimeMgmt.OpeningHourMgmtRepository;
import com.zerowaiting.zwapi.store.manager.storeMgmt.domain.Store;
import com.zerowaiting.zwapi.store.manager.storeMgmt.domain.StoreAmenity;
import com.zerowaiting.zwapi.store.manager.storeMgmt.domain.StoreDiscountEvent;
import com.zerowaiting.zwapi.store.manager.storeMgmt.domain.StoreThumbnail;
import com.zerowaiting.zwapi.store.manager.storeMgmt.infrastructures.*;
import com.zerowaiting.zwapi.store.shared.menu.domain.Menu;
import com.zerowaiting.zwapi.store.shared.table.domain.StoreTable;
import com.zerowaiting.zwapi.store.shared.table.infrastructure.StoreTableRepository;
import com.zerowaiting.zwapi.store.shared.table.infrastructure.TableTimeSlotRepository;
import com.zerowaiting.zwapi.store.user.storeInfo.dto.*;
import com.zerowaiting.zwapi.store.user.storeInfo.dto.availtable.AvailableTableTimeToday;
import com.zerowaiting.zwapi.store.user.storeInfo.dto.availtable.AvailableTableTimeTodayResponse;
import com.zerowaiting.zwapi.store.user.storeInfo.dto.availtable.TimeslotDto;
import com.zerowaiting.zwapi.store.user.wish.WishStoreRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PathVariable;

import java.time.LocalDateTime;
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
    private final MenuRepository menuRepository;
    private final TableTimeSlotRepository timeSlotRepository;
    private final ModelMapper modelMapper;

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
                .mainCategory(store.getMainCategory())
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

            LocalDateTime today = LocalDateTime.now();
            LocalDateTime startOfDay = today.toLocalDate().atStartOfDay();
            LocalDateTime endOfDay = startOfDay.plusDays(1);

            // 오늘 날짜 기준으로 해당 가게에서 가능한 timeslot을 찾아서 보내줘야 함.
            List<StoreTable> tableList = storeTableRepository.findByStore(store);

            List<AvailableTableTimeToday> availableTableTimeTodayList = tableList.stream().map(table -> {
                AvailableTableTimeToday dto = modelMapper.map(table, AvailableTableTimeToday.class);

                List<TimeslotDto> timeslotDtos = timeSlotRepository
                        .findAllByStoreTableIdAndDateTime(table.getId(), startOfDay, endOfDay)
                        .stream()
                        .map(slot -> modelMapper.map(slot, TimeslotDto.class))
                        .toList();

                dto.setTimeslotDtoList(timeslotDtos);
                return dto;
            }).toList();

            return new AvailableTableTimeTodayResponse(availableTableTimeTodayList);
        }catch (IllegalArgumentException e) {
            throw e;
        } catch (Exception e) {
            throw new IllegalArgumentException("금일 예약 가능한 테이블 및 시간대 불러오기에 실패하였습니다.");
        }
    }

//    public AvailableTableTimeResponse getAvailableTableTime(Long storeId, AvailableConditionRequest request) {
//        checkUser();
//
//        try {
//            Store store = storeRepository.findById(storeId)
//                    .orElseThrow(() -> new IllegalArgumentException("해당 가게를 찾을 수 없습니다."));
//
//            // 1. 요청받은 날짜와 시간 파싱
//            LocalDate targetDate = LocalDate.parse(request.getDate(), DateTimeFormatter.ofPattern("yyyy-MM-dd"));
//            LocalTime targetTime = LocalTime.parse(request.getTime(), DateTimeFormatter.ofPattern("HH:mm:ss"));
//
//            // 유저가 이용하길 원하는 정확한 시작/종료 시간
//            LocalDateTime reqStart = targetDate.atTime(targetTime);
//            LocalDateTime reqEnd = reqStart.plusMinutes(request.getOccupiedTime());
//
//            // 타임 슬롯 계산을 위한 해당 날짜의 0시와 23시59분
//            LocalDateTime startOfDay = targetDate.atStartOfDay();
//            LocalDateTime endOfDay = targetDate.atTime(23, 59, 59);
//
//            List<ReservationStatus> blockingStatuses = List.of(
//                    ReservationStatus.APPROVED,
//                    ReservationStatus.PAYMENT_CONFIRMED,
//                    ReservationStatus.USING_COMPLETED
//            );
//
//            List<StoreTable> tables = storeTableRepository.findByStoreId(storeId);
//            List<AvailableTableTimeDto> storeTableDtos = new ArrayList<>();
//
//            // 🌟 테이블 결합을 위한 '요청 시간에 비어있는 총 인원수' 합계 변수
//            int totalAvailableCapacityAtReqTime = 0;
//            List<Long> freeTableIdsAtReqTime = new ArrayList<>();
//
//            for (StoreTable table : tables) {
//                // 해당 날짜의 예약 내역 조회
//                List<Reservation> targetDayReservations = reserveRepository.findByTableIdAndDateTimeBetweenAndStatusIn(
//                        table.getId(), startOfDay, endOfDay, blockingStatuses
//                );
//
//                // 🌟 2. 유저가 요청한 [특정 시간대]에 이 테이블이 비어있는지 검사
//                boolean isFreeAtReqTime = true;
//                for (Reservation res : targetDayReservations) {
//                    LocalDateTime resStart = res.getDateTime();
//                    LocalDateTime resEnd = resStart.plusMinutes(res.getOccupiedTime());
//
//                    // 요청 시간이 기존 예약 시간과 겹친다면 차단
//                    //중첩 조건: 1. 유저의 시작 시간이 기존 예약 중간에 걸칠 때
//                    //2. 유저의 종료 시간이 기존 예약 중간에 걸칠 때
//                    //3. 유저가 예약하려는 시간이 기존 예약을 통째로 감쌀 때
//                    if ((reqStart.isEqual(resStart) || reqStart.isAfter(resStart)) && reqStart.isBefore(resEnd) ||
//                            (reqEnd.isAfter(resStart) && (reqEnd.isEqual(resEnd) || reqEnd.isBefore(resEnd))) ||
//                            (reqStart.isBefore(resStart) && reqEnd.isAfter(resEnd))) {
//                        isFreeAtReqTime = false;
//                        break;
//                    }
//                }
//
//                // 해당 시간에 테이블이 비어있고, 테이블 자체가 활성 상태(고장X)라면 인원수 누적
//                if (isFreeAtReqTime && table.getIsActive()) {
//                    totalAvailableCapacityAtReqTime += table.getTableCapacity();
//                    freeTableIdsAtReqTime.add(table.getId());
//                }
//
//                // 3. 하루 전체의 타임 슬롯 생성 (09:00 ~ 22:00)
//                List<AvailableTimeDto> timeDtos = new ArrayList<>();
//                LocalTime slotTime = LocalTime.of(9, 0);
//                LocalTime closingTime = LocalTime.of(22, 0);
//
//                while (!slotTime.isAfter(closingTime)) {
//                    LocalDateTime currentSlotDateTime = targetDate.atTime(slotTime);
//                    boolean isAvailable = true;
//
//                    for (Reservation res : targetDayReservations) {
//                        LocalDateTime resStart = res.getDateTime();
//                        LocalDateTime resEnd = resStart.plusMinutes(res.getOccupiedTime());
//
//                        if ((currentSlotDateTime.isEqual(resStart) || currentSlotDateTime.isAfter(resStart))
//                                && currentSlotDateTime.isBefore(resEnd)) {
//                            isAvailable = false;
//                            break;
//                        }
//                    }
//                    timeDtos.add(new AvailableTimeDto(slotTime.format(DateTimeFormatter.ofPattern("HH:mm")), isAvailable));
//                    slotTime = slotTime.plusMinutes(30);
//                }
//
//                // 임시 DTO 생성 (isActive는 밑에서 일괄 계산 후 교체)
//                AvailableTableTimeDto tableDto = AvailableTableTimeDto.builder()
//                        .tableId(table.getId())
//                        .tableNumber(table.getTableNumber())
//                        .tableName(table.getTableName() != null ? table.getTableName() : "")
//                        .coordinates(AvailableTableTimeDto.CoordinatesDto.builder()
//                                .start(new AvailableTableTimeDto.PointDto(table.getStartX(), table.getStartY()))
//                                .end(new AvailableTableTimeDto.PointDto(table.getEndX(), table.getEndY()))
//                                .build())
//                        .tableCapacity(table.getTableCapacity())
//                        .isActive(false) // 임시로 false 부여
//                        .availableTime(timeDtos)
//                        .build();
//
//                storeTableDtos.add(tableDto);
//            }
//
//            // 🌟 4. 명세서 요구사항(테이블 결합) 적용하여 isActive 최종 결정
//            for (int i = 0; i < storeTableDtos.size(); i++) {
//                AvailableTableTimeDto dto = storeTableDtos.get(i);
//                boolean isThisTableFree = freeTableIdsAtReqTime.contains(dto.getTableId());
//                boolean finalIsActive = false;
//
//                if (isThisTableFree) {
//                    // 이 테이블 혼자서 인원을 수용할 수 있거나 OR 비어있는 테이블들을 합쳤을 때 인원 수용이 가능하다면 true!
//                    if (dto.getTableCapacity() >= request.getHeadCount() || totalAvailableCapacityAtReqTime >= request.getHeadCount()) {
//                        finalIsActive = true;
//                    }
//                }
//
//                // DTO 리스트 내 객체 업데이트 (isActive 값 확정)
//                storeTableDtos.set(i, AvailableTableTimeDto.builder()
//                        .tableId(dto.getTableId())
//                        .tableNumber(dto.getTableNumber())
//                        .tableName(dto.getTableName())
//                        .coordinates(dto.getCoordinates())
//                        .tableCapacity(dto.getTableCapacity())
//                        .isActive(finalIsActive) // 🌟 계산된 상태
//                        .availableTime(dto.getAvailableTime())
//                        .build());
//            }
//
//            return new AvailableTableTimeResponse(storeTableDtos);
//
//        } catch (IllegalArgumentException e) {
//            throw e;
//        } catch (Exception e) {
//            throw new IllegalArgumentException("원하는 조건의 예약 가능한 테이블 및 시간대 불러오기에 실패하였습니다.");
//        }
//    }

    public TimeAttackMenuResponse getTimeAttackMenus(Long storeId) {
        try {
            // 1. 가게 존재 여부 확인
            Store store = storeRepository.findById(storeId)
                    .orElseThrow(() -> new IllegalArgumentException("해당 가게를 찾을 수 없습니다."));

            // 2. 해당 가게의 메뉴 중 타임어택이 적용된(true) 메뉴만 조회
            List<Menu> timeAttackMenus = menuRepository.findByStoreIdAndTimeAttackTrue(storeId);

            // 3. DTO 변환
            List<TimeAttackMenuResponse.TimeAttackMenuDto> menuDtos = timeAttackMenus.stream()
                    .map(menu -> TimeAttackMenuResponse.TimeAttackMenuDto.builder()
                            .menuId(menu.getId())
                            .imgName(menu.getImgName() != null ? menu.getImgName() : "") // null 방어 로직
                            .imgPath(menu.getImgPath() != null ? menu.getImgPath() : "")
                            .dishCategory(menu.getDishCategory())
                            .classification(menu.getClassification())
                            .name(menu.getName())
                            .price(menu.getPrice())
                            .signatureDish(menu.getSignatureDish())
                            .recommendedDish(menu.getRecommendedDish())
                            .timeAttack(menu.getTimeAttack())
                            .discountPercent(menu.getDiscountPercent())
                            .timeLimit(menu.getTimeLimit())
                            .build())
                    .collect(Collectors.toList());

            return new TimeAttackMenuResponse(menuDtos);

        } catch (IllegalArgumentException e) {
            throw e;
        } catch (Exception e) {
            // 명세서에 지정된 에러 메시지(기본) 처리
            throw new IllegalArgumentException("타임어택 정보 불러오기에 실패하였습니다.");
        }
    }
}
