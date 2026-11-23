package com.zerowaiting.zwapi.store.user.home;


import com.zerowaiting.zwapi.store.manager.menuMgmt.MenuRepository;
import com.zerowaiting.zwapi.store.manager.storeMgmt.domain.Store;
import com.zerowaiting.zwapi.store.manager.storeMgmt.domain.StoreLocation;
import com.zerowaiting.zwapi.store.manager.storeMgmt.domain.StoreThumbnail;
import com.zerowaiting.zwapi.store.manager.storeMgmt.infrastructures.StoreLocationRepository;
import com.zerowaiting.zwapi.store.manager.storeMgmt.infrastructures.StoreRepository;
import com.zerowaiting.zwapi.store.manager.storeMgmt.infrastructures.StoreThumbnailRepository;
import com.zerowaiting.zwapi.store.shared.menu.domain.Menu;
import com.zerowaiting.zwapi.store.user.home.dto.*;
import com.zerowaiting.zwapi.store.user.home.dto.eventstore.EventStoreResponse;
import com.zerowaiting.zwapi.store.user.home.dto.eventstore.EventStoreResponseList;
import com.zerowaiting.zwapi.store.user.home.dto.newstore.NewStoreResponse;
import com.zerowaiting.zwapi.store.user.home.dto.newstore.NewStoreResponseList;
import com.zerowaiting.zwapi.store.user.home.dto.recentstore.RecentStoreResponse;
import com.zerowaiting.zwapi.store.user.home.dto.recentstore.RecentStoreResponseList;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.geo.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static com.zerowaiting.zwapi.global.util.identity.CheckRole.checkUser;
import static com.zerowaiting.zwapi.global.util.identity.IdentityGetterUtil.getIdentityInfo;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class HomeStoreService {
    private final HomeStoreRepository homeStoreRepository;
    private final ModelMapper modelMapper;
    private final StoreThumbnailRepository thumbnailRepository;
    private final StoreRepository storeRepository;
    private final MenuRepository menuRepository;

    //mongoDB 레포지토리 주입
    private final StoreLocationRepository storeLocationRepository;
    //타임어택 가게 불러오기
    public TimeAttackStoreResponse getTimeAttackStores( Double longitude, Double latitude) {
        checkUser();

        try{
            //1. 몽고DB에서 반경 5km 이내의 가게 찾기
            System.out.println(longitude + ", " + latitude);
            Point location = new Point(longitude, latitude);
            Distance distance = new Distance(5.0, Metrics.KILOMETERS); // 5Km 반경 설정
            Pageable pageable = PageRequest.of(0, 50);  //최대 50개

            //mongoDB의 공간 검색 기능
            var geoPage = storeLocationRepository.findByLocationNear(location, distance, pageable);
            System.out.println("geoPage: " + latitude);


            // 가게 ID를 Key로, 거리(m 단위)를 Value로 저장할 Map 생성
            Map<Long, Integer> nearbyStoreDistances = new HashMap<>();

            for (GeoResult<StoreLocation> result : geoPage.getContent()) {
                Long storeId = result.getContent().getStoreId();
                // 몽고DB가 계산해준 거리를 미터(m) 단위로 변환하여 저장
                Integer distMeter = (int) (result.getDistance().getValue() * 1000);
                nearbyStoreDistances.put(storeId, distMeter);
            }

            List<Long> nearbyStoreIds = nearbyStoreDistances.keySet().stream().toList();
            System.out.println("nearbyStoreIds: " + nearbyStoreIds);


            if (nearbyStoreIds.isEmpty()) {
                // 반경 5km 내에 타임어택은 커녕 아무 가게도 없으면 빈 리스트 반환
                return new TimeAttackStoreResponse(List.of());
            }


            List<Store> stores = storeRepository.findAllById(nearbyStoreIds);
            Map<Long, List<Menu>> menuMap = new HashMap<>();
            for (Long storeId : nearbyStoreIds) {
                List<Menu> menuList = menuRepository.findAllByStoreId(storeId);
                menuMap.put(storeId, menuList);
            }

            // 메뉴 중 timeAttack이 하나라도 true인 가게만 필터링
            List<Store> timeAttackStores = stores.stream()
                    .filter(store -> {
                        List<Menu> menus = menuMap.getOrDefault(store.getId(), List.of());
                        return menus.stream().anyMatch(Menu::getTimeAttack);
                    })
                    .toList();

            List<TimeAttackStoreResponse.TimeAttackStoreDto> dtoList = timeAttackStores.stream()
                    .map(store -> {
                        Integer dist = nearbyStoreDistances.getOrDefault(store.getId(), 0);

                        String mainImgName = "";
                        String mainImgPath = "";

                        if (store.getThumbnails() != null && !store.getThumbnails().isEmpty()) {
                            StoreThumbnail mainThumbnail = store.getThumbnails().stream()
                                    .min(Comparator.comparingInt(StoreThumbnail::getImgOrder))
                                    .orElse(store.getThumbnails().getFirst());

                            mainImgName = mainThumbnail.getImgName();
                            mainImgPath = mainThumbnail.getImgPath();
                        }

                        return TimeAttackStoreResponse.TimeAttackStoreDto.builder()
                                .storeId(store.getId())
                                .name(store.getName())
                                .distance(dist)
                                .event(store.getDiscountEvent() != null ? store.getDiscountEvent() : "")
                                .intro(store.getIntro())
                                .imgName(mainImgName)
                                .imgPath(mainImgPath)
                                .build();
                    }).collect(Collectors.toList());

            return TimeAttackStoreResponse.builder().timeAttackStores(dtoList).build();
        }catch (Exception e) {
            log.error("타임어택 가게 불러오기 실패", e);
            throw new IllegalStateException("타임어택 가게 불러오기에 실패하였습니다.");
        }
    }

    //최근 방문 가게 목록 조회
    public RecentStoreResponseList getRecentStores() {
        checkUser();
        Long userId = getIdentityInfo().getId();
        try{
            List<RecentStoreResponse> storeList = homeStoreRepository.findRecentVisitedStores(userId)
                    .stream()
                    .distinct() //중복제거
                    .limit(10)
                    .map(store -> {
                        RecentStoreResponse response = modelMapper.map(store, RecentStoreResponse.class);

                        //거리계산 로직 필요
                        response.setDistance(null);

                        List<StoreThumbnail> thumbnails = thumbnailRepository.findByStoreId(store.getId());
                        if (thumbnails != null && !thumbnails.isEmpty()) {
                            StoreThumbnail repImg = thumbnails.get(0);
                            response.setImgName(repImg.getImgName());
                            response.setImgPath(repImg.getImgPath());
                        } else {
                            response.setImgName("");
                            response.setImgPath("");
                        }
                        return response;
                    })
                    .toList();
            System.out.println("storeList: " + storeList);

            return RecentStoreResponseList.builder().recentVisitedStore(storeList).build();
        }catch (Exception e) {
            throw new IllegalStateException("최근 방문 가게 불러오기에 실패했습니다.");
        }
    }

    //할인/이벤트 가게 리스트 조회
    public EventStoreResponseList getDiscountEventStores() {
        checkUser();
        try{
            List<EventStoreResponse> eventStoreResponseList = homeStoreRepository.findByDiscountEventIsNotNull()
                    .stream()
                    .map(store -> {
                        EventStoreResponse response = modelMapper.map(store, EventStoreResponse.class);
                        response.setDistance(null);

                        List<StoreThumbnail> thumbnails = thumbnailRepository.findByStoreId(store.getId());
                        if (thumbnails != null && !thumbnails.isEmpty()) {
                            StoreThumbnail repImg = thumbnails.getFirst();
                            response.setImgName(repImg.getImgName());
                            response.setImgPath(repImg.getImgPath());
                        } else {
                            response.setImgName("");
                            response.setImgPath("");
                        }
                        return response;
                    })
                    .toList();

            return EventStoreResponseList.builder().discountEventStore(eventStoreResponseList).build();
        } catch (Exception e) {
            throw new IllegalStateException("할인/이벤트 가게 불러오기에 실패하였습니다.");
        }
    }

    //새로 오픈한 가게 리스트 조회
    public NewStoreResponseList getNewStores() {
        checkUser();
        try{
            List<NewStoreResponse> newStoreResponseList = homeStoreRepository.findTop10ByOrderByCreatedAtDesc()
                    .stream()
                    .map(store -> {
                        NewStoreResponse response = modelMapper.map(store, NewStoreResponse.class);
                        response.setDistance(null);

                        List<StoreThumbnail> thumbnails = thumbnailRepository.findByStoreId(store.getId());
                        if (thumbnails != null && !thumbnails.isEmpty()) {
                            StoreThumbnail repImg = thumbnails.getFirst();
                            response.setImgName(repImg.getImgName());
                            response.setImgPath(repImg.getImgPath());
                        } else {
                            response.setImgName("");
                            response.setImgPath("");
                        }
                        return response;
                    })
                    .toList();

            return NewStoreResponseList.builder().newStore(newStoreResponseList).build();
        } catch (Exception e) {
            throw new IllegalStateException("새로 오픈한 가게 불러오기에 실패했습니다.");
        }
    }

    //가격대별 가게 목록 조회
    public StoreByPriceResponseList getStoresByPriceRange(Integer minPrice, Integer maxPrice) {
        checkUser();
        try{
            List<StoreByPriceResponse> storeByPriceResponseList = homeStoreRepository.findStoresByMenuPriceRange(minPrice, maxPrice)
                    .stream()
                    .map(store->{
                        StoreByPriceResponse response = modelMapper.map(store, StoreByPriceResponse.class);
                        response.setDistance(null);

                        //해당 가게 썸네일 목록 가져옴
                        List<StoreThumbnail> thumbnails = thumbnailRepository.findByStoreId(store.getId());
                        //이미지가 하나라도 존재하면 첫 번째 이미지(대표)를 세팅합니다.
                        if (thumbnails != null && !thumbnails.isEmpty()) {
                            StoreThumbnail repImg = thumbnails.getFirst(); // 첫 번째 이미지를 대표로 사용
                            response.setImgName(repImg.getImgName());       //
                            response.setImgPath(repImg.getImgPath());       //
                        } else {
                            // 이미지가 아예 없는 가게일 경우 기본값 처리
                            response.setImgName("");
                            response.setImgPath("");
                        }
                        return response;
                    })
                    .toList();

            return StoreByPriceResponseList.builder().priceRangeStores(storeByPriceResponseList).build();
        } catch (Exception e) {
            throw new IllegalStateException("가게 불러오기에 실패하였습니다.");
        }
    }
}
