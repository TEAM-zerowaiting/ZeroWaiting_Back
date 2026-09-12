package com.zerowaiting.zwapi.store.user.search;

import com.zerowaiting.zwapi.store.manager.storeMgmt.domain.Store;
import com.zerowaiting.zwapi.store.manager.storeMgmt.domain.StoreAmenity;
import com.zerowaiting.zwapi.store.manager.storeMgmt.domain.StoreLocation;
import com.zerowaiting.zwapi.store.manager.storeMgmt.domain.StoreThumbnail;
import com.zerowaiting.zwapi.store.manager.storeMgmt.infrastructures.StoreAmenityRepository;
import com.zerowaiting.zwapi.store.manager.storeMgmt.infrastructures.StoreLocationRepository;
import com.zerowaiting.zwapi.store.manager.storeMgmt.infrastructures.StoreRepository;
import com.zerowaiting.zwapi.store.shared.openingTime.StoreOpeningHoursRepository;
import com.zerowaiting.zwapi.store.user.search.dto.RequirementsRequest;
import com.zerowaiting.zwapi.store.user.search.dto.RequirementsDto;
import com.zerowaiting.zwapi.store.user.search.dto.SearchStoreResponse;
import com.zerowaiting.zwapi.store.user.wish.Wish;
import com.zerowaiting.zwapi.store.user.wish.WishStoreRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.geo.Distance;
import org.springframework.data.geo.GeoResult;
import org.springframework.data.geo.Metrics;
import org.springframework.data.geo.Point;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.data.domain.Pageable;

import java.util.*;
import java.util.stream.Collectors;

import static com.zerowaiting.zwapi.global.util.identity.CheckRole.checkUser;
import static com.zerowaiting.zwapi.global.util.identity.IdentityGetterUtil.getIdentityInfo;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SearchStoreService {
    private final StoreRepository storeRepository;
    private final WishStoreRepository wishStoreRepository;
    private final StoreLocationRepository storeLocationRepository;
    private final StoreAmenityRepository storeAmenityRepository;
    private final StoreOpeningHoursRepository storeOpeningHoursRepository;


    public SearchStoreResponse searchStores(RequirementsRequest request, Long prev) {
        checkUser();
        Long userId = getIdentityInfo().getId();

        try {
            // 1. nearby 조건이면 MongoDB에서 근처 가게 ID 먼저 추출
            List<Long> nearbyStoreIds = null;
            Map<Long, Integer> distanceMap = new HashMap<>();

            if (Boolean.TRUE.equals(request.getNearby())
                    && request.getLatitude() != null
                    && request.getLongitude() != null) {

                Point location = new Point(request.getLongitude(), request.getLatitude());
                Distance distance = new Distance(5.0, Metrics.KILOMETERS);
                Pageable pageable = PageRequest.of(0, 50);

                var geoPage = storeLocationRepository.findByLocationNear(location, distance, pageable);

                nearbyStoreIds = new ArrayList<>();
                for (GeoResult<StoreLocation> result : geoPage.getContent()) {
                    Long storeId = result.getContent().getStoreId();
                    Integer distMeter = (int) (result.getDistance().getValue() * 1000);
                    nearbyStoreIds.add(storeId);
                    distanceMap.put(storeId, distMeter);
                }

                if (nearbyStoreIds.isEmpty()) {
                    return SearchStoreResponse.builder()
                            .requirementsDtoList(List.of())
                            .wishList(List.of())
                            .build();
                }
            }

            // 2. QueryDSL 동적 쿼리
            List<Store> stores = storeRepository.findStoresByDynamicQuery(request, nearbyStoreIds);

            if (stores.isEmpty()) {
                return SearchStoreResponse.builder()
                        .requirementsDtoList(List.of())
                        .wishList(List.of())
                        .build();
            }

            // 3. 찜 목록 먼저 조회 (N+1 방지)
            List<Wish> wishList = wishStoreRepository.findByUserId(userId);
            Map<Long, Long> wishStoreMap = wishList.stream()
                    .collect(Collectors.toMap(
                            wish -> wish.getStore().getId(),
                            Wish::getId
                    ));

            // 4. DTO 변환
// 4. DTO 변환 부분에 추가
            List<RequirementsDto> storeList = stores.stream()
                    .map(store -> {
                        RequirementsDto response = new RequirementsDto();

                        response.setStoreId(store.getId());
                        response.setIsActive(store.getIsActive());
                        response.setName(store.getName());
                        response.setIntro(store.getIntro());
                        response.setDescription(store.getExplanation());
                        response.setEvent(store.getDiscountEvent());
                        response.setCategory(store.getMainCategory() != null
                                ? store.getMainCategory().name() : null);
                        response.setThumbnails(store.getThumbnails().stream()
                                .sorted(Comparator.comparing(StoreThumbnail::getImgOrder))
                                .map(StoreThumbnail::getImgPath)
                                .toList());

                        response.setDistance(distanceMap.getOrDefault(store.getId(), null));
                        response.setIsLiked(wishStoreMap.containsKey(store.getId()));

                        List<String> amenities = storeAmenityRepository
                                .findByStoreId(store.getId())
                                .stream()
                                .map(StoreAmenity::getAmenity)
                                .toList();
                        response.setAmenities(amenities);

                        storeOpeningHoursRepository.findFirstByStoreId(store.getId())
                                .ifPresent(hours -> {
                                    response.setOpenTime(hours.getOpenTime().toString());
                                    response.setCloseTime(hours.getCloseTime().toString());
                                });

                        // 위경도 세팅
                        storeLocationRepository.findByStoreId(store.getId())
                                .ifPresent(loc -> {
                                    response.setLatitude((float) loc.getLocation().getY());
                                    response.setLongitude((float) loc.getLocation().getX());
                                });

                        response.setRegion(extractRegion(store.getAddress()));

                        return response;
                    })
                    .toList();

            // 5. wishMapList 변환
            List<Map<Long, Long>> wishMapList = wishList.stream()
                    .map(wish -> Map.of(wish.getStore().getId(), wish.getId()))
                    .toList();

            return SearchStoreResponse.builder()
                    .requirementsDtoList(storeList)
                    .wishList(wishMapList)
                    .build();

        } catch (Exception e) {
            System.out.println("검색 실패" + e);
            throw new IllegalStateException("불러오기에 실패했습니다.");
        }
    }
    private String extractRegion(String address) {
        if (address == null || address.isBlank()) return null;

        String[] parts = address.split(" ");
        if (parts.length < 2) return null;

        String first = parts[0]; // 예: "서울특별시", "경기도", "전라북도"

        // 광역시/특별시/특별자치시 → 두 번째 토큰에서 "구" 앞부분 추출
        if (first.endsWith("특별시") || first.endsWith("특별자치시")) {
            String gu = parts[1]; // 예: "강남구"
            return gu.replace("구", "").replace("군", "");
        }

        // 도 → 세 번째 토큰(시/군) 앞부분 추출
        if (first.endsWith("도")) {
            String city = parts[1]; // 예: "전주시", "춘천시"
            return city.replace("시", "").replace("군", "");
        }

        return parts[0];
    }
}
