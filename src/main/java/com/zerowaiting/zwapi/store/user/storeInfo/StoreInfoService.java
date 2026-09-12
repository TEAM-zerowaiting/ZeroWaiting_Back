package com.zerowaiting.zwapi.store.user.storeInfo;

import com.zerowaiting.zwapi.store.manager.menuMgmt.MenuRepository;
import com.zerowaiting.zwapi.store.manager.openingTimeMgmt.OpeningHourMgmtRepository;
import com.zerowaiting.zwapi.store.manager.storeMgmt.domain.Store;
import com.zerowaiting.zwapi.store.manager.storeMgmt.domain.StoreAmenity;
import com.zerowaiting.zwapi.store.manager.storeMgmt.domain.StoreDiscountEvent;
import com.zerowaiting.zwapi.store.manager.storeMgmt.domain.StoreThumbnail;
import com.zerowaiting.zwapi.store.manager.storeMgmt.infrastructures.*;
import com.zerowaiting.zwapi.store.manager.tableMgmt.FacilityMgmtRepository;
import com.zerowaiting.zwapi.store.manager.tableMgmt.dto.StoreFacilityDto;
import com.zerowaiting.zwapi.store.shared.menu.domain.Menu;
import com.zerowaiting.zwapi.store.shared.table.domain.StoreFacility;
import com.zerowaiting.zwapi.store.shared.table.domain.StoreTable;
import com.zerowaiting.zwapi.store.shared.table.infrastructure.StoreTableRepository;
import com.zerowaiting.zwapi.store.shared.table.infrastructure.TableTimeSlotRepository;
import com.zerowaiting.zwapi.store.user.storeInfo.dto.*;
import com.zerowaiting.zwapi.store.user.storeInfo.dto.availtable.AvailableTableTime;
import com.zerowaiting.zwapi.store.user.storeInfo.dto.availtable.AvailableTableTimeResponse;
import com.zerowaiting.zwapi.store.user.storeInfo.dto.availtable.TimeslotDto;
import com.zerowaiting.zwapi.store.user.wish.Wish;
import com.zerowaiting.zwapi.store.user.wish.WishStoreRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PathVariable;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import static com.zerowaiting.zwapi.global.util.identity.CheckRole.checkUser;
import static com.zerowaiting.zwapi.global.util.identity.IdentityGetterUtil.getIdentityInfo;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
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
    private final FacilityMgmtRepository facilityMgmtRepository;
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

        Optional<Wish> wish = wishStoreRepository.findByStoreIdAndUserId(storeId, userId);
        boolean isWished = false;
        Long wishId = null;
        if (wish.isPresent()) {
            isWished = true;
            wishId = wish.get().getId();
        }
        int wishCount = wishStoreRepository.countByStoreId(storeId);

        // 타임어택 기능 연동 필요(미구현)
        boolean isTimeAttack = false;

        StoreDto storeInfo = StoreDto.builder()
                .storeId(store.getId())
                .name(store.getName())
                .isTimeAttack(isTimeAttack)
                .isWished(isWished)
                .wishCount(wishCount)
                .wishId(wishId)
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

    public AvailableTableTimeResponse getAvailableTableTimeToday(@PathVariable Long storeId) {
        checkUser();

        try{
            Store store = storeRepository.findById(storeId)
                    .orElseThrow(() -> new IllegalArgumentException("해당 가게를 찾을 수 없습니다."));

            LocalDateTime today = LocalDateTime.now();
            LocalDateTime startOfDay = today.toLocalDate().atStartOfDay();
            LocalDateTime endOfDay = startOfDay.plusDays(1);

            // 오늘 날짜 기준으로 해당 가게에서 가능한 timeslot을 찾아서 보내줘야 함.
            List<StoreTable> tableList = storeTableRepository.findByStore(store);

            List<AvailableTableTime> availableTableTimeTodayList = tableList.stream().map(table -> {
                AvailableTableTime availableTableTime = modelMapper.map(table, AvailableTableTime.class);

                List<TimeslotDto> timeslotDtos = timeSlotRepository
                        .findAllByStoreTableIdAndDateTime(table.getId(), startOfDay, endOfDay)
                        .stream()
                        .map(slot -> modelMapper.map(slot, TimeslotDto.class))
                        .toList();
                availableTableTime.setTimeslotDtoList(timeslotDtos);

                boolean canReserve = timeslotDtos.stream().anyMatch(timeslotDto -> timeslotDto.getIsActive() == 0L);
                availableTableTime.setCanReserve(canReserve);

                return availableTableTime;
            }).toList();

            List<StoreFacility> storeFacilityList = facilityMgmtRepository.findByStoreId(storeId);
            List<StoreFacilityDto> storeFacilityDtoList = storeFacilityList.stream()
                    .map(facility -> modelMapper.map(facility, StoreFacilityDto.class))
                    .toList();

            return AvailableTableTimeResponse.builder()
                    .availableTableTime(availableTableTimeTodayList)
                    .storeFacilityList(storeFacilityDtoList)
                    .build();

        }catch (IllegalArgumentException e) {
            throw e;
        } catch (Exception e) {
            throw new IllegalArgumentException("금일 예약 가능한 테이블 및 시간대 불러오기에 실패하였습니다.");
        }
    }

    public AvailableTableTimeResponse getAvailableTableTime(Long storeId, AvailableConditionRequest request) {
        checkUser();

        log.info("[getAvailableTableTime] date: {}, time: {}, occupiedTime: {}, headCount: {}",
                request.getDate(), request.getTime(), request.getOccupiedTime(), request.getHeadCount());

        try {
            Store store = storeRepository.findById(storeId)
                    .orElseThrow(() -> new IllegalArgumentException("해당 가게를 찾을 수 없습니다."));

            List<StoreTable> tableList = storeTableRepository.findByStore(store);

            LocalDateTime targetDayStart = LocalDate.parse(request.getDate()).atStartOfDay();
            LocalDateTime targetDayEnd = targetDayStart.plusDays(1);
            LocalDate date = LocalDate.parse(request.getDate());
            LocalTime time = LocalTime.parse(request.getTime());
            LocalDateTime startTime = LocalDateTime.of(date, time);
            LocalDateTime endTime = startTime.plusMinutes(request.getOccupiedTime());

            List<AvailableTableTime> availableTableTimeTodayList = tableList.stream().map(table -> {

                List<TimeslotDto> timeslotDtos = timeSlotRepository
                        .findAllByStoreTableIdAndDateTime(table.getId(), targetDayStart, targetDayEnd)
                        .stream()
                        .map(slot -> TimeslotDto.builder()
                                .id(slot.getId())
                                .dateTime(slot.getId().getDateTime())
                                .isActive(slot.getIsActive())
                                .build())
                        .toList();

                boolean canReserve = timeslotDtos.stream()
                        .filter(timeslotDto -> {
                            LocalDateTime slotTime = timeslotDto.getDateTime();
                            return !slotTime.isBefore(startTime) && slotTime.isBefore(endTime);
                        })
                        .noneMatch(timeslotDto -> timeslotDto.getIsActive() != 0);

                return AvailableTableTime.builder()
                        .tableId(table.getId())
                        .tableNumber(table.getTableNumber())
                        .row(table.getRow())
                        .col(table.getCol())
                        .tableCapacity(table.getTableCapacity())
                        .minimumOrderAmount(table.getMinimumOrderAmount())
                        .canReserve(canReserve)
                        .timeslotDtoList(timeslotDtos)
                        .build();

            }).toList();

            List<StoreFacility> storeFacilityList = facilityMgmtRepository.findByStoreId(storeId);
            List<StoreFacilityDto> storeFacilityDtoList = storeFacilityList.stream()
                    .map(facility -> StoreFacilityDto.builder()
                            .col(facility.getCol())
                            .row(facility.getRow())
                            .type(facility.getTableType())
                            .build())
                    .toList();

            return AvailableTableTimeResponse.builder()
                    .availableTableTime(availableTableTimeTodayList)
                    .storeFacilityList(storeFacilityDtoList)
                    .build();

        } catch (IllegalArgumentException e) {
            throw e;
        } catch (Exception e) {
            log.error("[getAvailableTableTime] 에러: ", e);
            throw new IllegalArgumentException("원하는 조건의 예약 가능한 테이블 및 시간대 불러오기에 실패하였습니다.");
        }
    }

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
