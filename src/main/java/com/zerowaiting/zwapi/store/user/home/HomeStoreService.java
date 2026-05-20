package com.zerowaiting.zwapi.store.user.home;


import com.zerowaiting.zwapi.store.manager.menuMgmt.MenuRepository;
import com.zerowaiting.zwapi.store.manager.storeMgmt.domain.Store;
import com.zerowaiting.zwapi.store.manager.storeMgmt.domain.StoreThumbnail;
import com.zerowaiting.zwapi.store.manager.storeMgmt.infrastructures.StoreLocationRepository;
import com.zerowaiting.zwapi.store.manager.storeMgmt.infrastructures.StoreThumbnailRepository;
import com.zerowaiting.zwapi.store.user.home.dto.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.geo.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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

    //mongoDB 레포지토리 주입
    private final StoreLocationRepository storeLocationRepository;
    //타임어택 가게 불러오기
    public TimeAttackStoreResponse getTimeAttackStores(Double latitude, Double longitude) {
        checkUser();

        try{
            //1. 몽고DB에서 반경 5km 이내의 가게 찾기
            Point location = new Point(latitude, longitude);
            Distance distance = new Distance(5.0, Metrics.KILOMETERS); // 5Km 반경 설정
            Pageable pageable = PageRequest.of(0, 50);  //최대 50개

            //mongoDB의 공간 검색 기능
            var geoPage = storeLocationRepository.findByLocationNear(location, distance, pageable);

            // 가게 ID를 Key로, 거리(m 단위)를 Value로 저장할 Map 생성
            Map<Long, Integer> nearbyStoreDistances = new HashMap<>();

            for (GeoResult<com.zerowaiting.zwapi.store.manager.storeMgmt.domain.StoreLocation> result : geoPage.getContent()) {
                Long storeId = result.getContent().getStoreId();
                // 몽고DB가 계산해준 거리를 미터(m) 단위로 변환하여 저장
                Integer distMeter = (int) (result.getDistance().getValue() * 1000);
                nearbyStoreDistances.put(storeId, distMeter);
            }

            List<Long> nearbyStoreIds = nearbyStoreDistances.keySet().stream().toList();

            if (nearbyStoreIds.isEmpty()) {
                // 반경 5km 내에 타임어택은 커녕 아무 가게도 없으면 빈 리스트 반환
                return new TimeAttackStoreResponse(List.of());
            }

            //2.mysql에서 꼼수 방지 로직 실행( 메인 메뉴 + 타임어택 여부 필터링)
            List<Store> timeAttackStores = homeStoreRepository.findStoresWithTimeAttackMainMenu(nearbyStoreIds);

            //3.mongoDB의 거리 정보와 mysql의 가게 정보를 조합하여 DTO 생성
            List<TimeAttackStoreResponse.TimeAttackStoreDto> dtoList = timeAttackStores.stream()
                    .map(store -> {
                        // MongoDB에서 계산해둔 해당 가게의 거리값(m) 꺼내기
                        Integer dist = nearbyStoreDistances.getOrDefault(store.getId(), 0);

                        // 🌟 대표 이미지(썸네일) 추출 로직
                        String mainImgName = "";
                        String mainImgPath = "";

                        // 가게에 등록된 썸네일이 있다면, imgOrder가 가장 빠른(작은) 썸네일을 대표 이미지로 사용
                        if (store.getThumbnails() != null && !store.getThumbnails().isEmpty()) {
                            StoreThumbnail mainThumbnail = store.getThumbnails().stream()
                                    .min(java.util.Comparator.comparingInt(StoreThumbnail::getImgOrder))
                                    .orElse(store.getThumbnails().get(0));

                            mainImgName = mainThumbnail.getImgName();
                            mainImgPath = mainThumbnail.getImgPath();
                        }

                        return TimeAttackStoreResponse.TimeAttackStoreDto.builder()
                                .storeId(store.getId())
                                .name(store.getName())
                                .distance(dist) // 명세서 요구대로 m 단위로 주입
                                .event(store.getDiscountEvent() != null ? store.getDiscountEvent() : "")
                                .intro(store.getIntro())
                                .imgName(mainImgName)
                                .imgPath(mainImgPath)
                                .build();
                    }).collect(Collectors.toList());

            return new TimeAttackStoreResponse(dtoList);
        }catch (Exception e) {
            log.error("타임어택 가게 불러오기 실패", e);
            throw new IllegalStateException("타임어택 가게 불러오기에 실패하였습니다.");
        }
    }

    //최근 방문 가게 목록 조회
    public List<RecentStoreResponse> getRecentStores() {
        checkUser();
        Long userId = getIdentityInfo().getId();
        try{
            return homeStoreRepository.findRecentVisitedStores(userId)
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
        }catch (Exception e) {
            throw new IllegalStateException("최근 방문 가게 불러오기에 실패했습니다.");
        }
    }

    //할인/이벤트 가게 리스트 조회
    public List<EventStoreResponse> getDiscountEventStores() {
        checkUser();
        try{
            return homeStoreRepository.findByDiscountEventIsNotNull()
                    .stream()
                    .map(store -> {
                        EventStoreResponse response = modelMapper.map(store, EventStoreResponse.class);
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
        } catch (Exception e) {
            throw new IllegalStateException("할인/이벤트 가게 불러오기에 실패하였습니다.");
        }
    }

    //새로 오픈한 가게 리스트 조회
    public List<NewStoreResponse> getNewStores() {
        checkUser();
        try{
            return homeStoreRepository.findTop10ByOrderByCreatedAtDesc()
                    .stream()
                    .map(store -> {
                        NewStoreResponse response = modelMapper.map(store, NewStoreResponse.class);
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
        } catch (Exception e) {
            throw new IllegalStateException("새로 오픈한 가게 불러오기에 실패했습니다.");
        }
    }

    //가격대별 가게 목록 조회
    public List<StoreByPriceResponse> getStoresByPriceRange(Integer minPrice, Integer maxPrice) {
        checkUser();
        try{
            return homeStoreRepository.findStoresByMenuPriceRange(minPrice, maxPrice)
                    .stream()
                    .map(store->{
                        StoreByPriceResponse response = modelMapper.map(store, StoreByPriceResponse.class);
                        response.setDistance(null);

                        //해당 가게 썸네일 목록 가져옴
                        List<StoreThumbnail> thumbnails = thumbnailRepository.findByStoreId(store.getId());
                        //이미지가 하나라도 존재하면 첫 번째 이미지(대표)를 세팅합니다.
                        if (thumbnails != null && !thumbnails.isEmpty()) {
                            StoreThumbnail repImg = thumbnails.get(0); // 첫 번째 이미지를 대표로 사용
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
        } catch (Exception e) {
            throw new IllegalStateException("가게 불러오기에 실패하였습니다.");
        }
    }
}
