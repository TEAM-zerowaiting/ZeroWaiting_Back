package com.zerowaiting.zwapi.store.user.nearby;

import com.zerowaiting.zwapi.store.manager.storeMgmt.dto.StoreThumbnailDto;
import com.zerowaiting.zwapi.store.manager.storeMgmt.infrastructures.StoreLocationRepository;
import com.zerowaiting.zwapi.store.manager.storeMgmt.infrastructures.StoreRepository;
import com.zerowaiting.zwapi.store.user.nearby.dto.NearbyResponse;
import com.zerowaiting.zwapi.store.user.wish.WishStoreRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.geo.Distance;
import org.springframework.data.geo.Metrics;
import org.springframework.data.geo.Point;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static com.zerowaiting.zwapi.global.util.identity.CheckRole.checkUser;
import static com.zerowaiting.zwapi.global.util.identity.IdentityGetterUtil.getIdentityInfo;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class NearbyStoreService {
    private final StoreRepository storeRepository;
    private final StoreLocationRepository storeLocationRepository;
    private final WishStoreRepository wishStoreRepository;
    private final ModelMapper modelMapper;

    public List<NearbyResponse> getNearbyStores(Double lng, Double lat, Long prev) {
        checkUser();
        Long userId = getIdentityInfo().getId();

//        try{
//            long offset = (prev != null) ? prev : 0L;
//            int pageSize = 10;
//            int pageNumber = (int)(offset / pageSize); // prev(건너뛸 개수)를 페이지 번호로 변환
//
//            //1. mogoDB에서 5km 이내의 데이터와 '실제 거리'를 가져옴.
//            Point currentPoint = new Point(lng, lat);
//            Distance radius = new Distance(5.0, Metrics.KILOMETERS);    //반경 5km
//            var geoPage = storeLocationRepository.findByLocationNear(currentPoint, radius, PageRequest.of(pageNumber, pageSize));
//
//            if(geoPage.isEmpty()) {
//                return List.of();
//            }
//
//            //2. mongoDB 결과에서 sotreId 추출 및 거리 정보 매핑
//            //가게 ID: key, 나와의 거리: value로 저장
//            Map<Long, Double> distanceMap = geoPage.getContent().stream()
//                    .collect(Collectors.toMap(
//                            result->result.getContent().getStoreId(),
//                            result->result.getDistance().getValue()*1000
//                    ));
//
//            List<Long> storeIds = geoPage.getContent().stream()
//                    .map(result->result.getContent().getStoreId())
//                    .toList();
//
//
//            //3. MySQL에서 상세 정보 조회(MongoDB에서 찾은 ID 기준)
//            var stores = storeRepository.findNearbyStores(storeIds);
//
//            //4. DTO 변환 및 매핑
//            return stores.stream()
//                    .map(store -> {
//                        NearbyResponse response = modelMapper.map(store, NearbyResponse.class);
//                        response.setStoreId(store.getId());
//
//                        //소수점 버림
//                        Double exactDistance = distanceMap.get(store.getId());
//                        if(exactDistance != null) {
//                            response.setDistance(exactDistance.intValue());
//                        }
//
//                        //썸네일 설정
//                        if(store.getThumbnails() != null) {
//                            List<StoreThumbnailDto> thumbnailDtos = store.getThumbnails().stream()
//                                    .map(t -> modelMapper.map(t, StoreThumbnailDto.class))
//                                    .toList();
//                            response.setThumbnails(thumbnailDtos);
//                        }
//
//                        //찜 여부
//                        response.setIsDibs(wishStoreRepository.existsByStore_IdAndUser_id(store.getId(), userId));
//                        return response;
//                    })
//                    .toList();
//
//        } catch (Exception e) {
//            e.printStackTrace();
//            throw new IllegalStateException("불러오기에 실패했습니다.");
//        }

        long offset = (prev != null) ? prev : 0L;
        int pageSize = 10;
        int pageNumber = (int) (offset / pageSize); // prev(건너뛸 개수)를 페이지 번호로 변환

        //1. mogoDB에서 5km 이내의 데이터와 '실제 거리'를 가져옴.
        Point currentPoint = new Point(lng, lat);
        Distance radius = new Distance(5.0, Metrics.KILOMETERS);    //반경 5km
        var geoPage = storeLocationRepository.findByLocationNear(currentPoint, radius, PageRequest.of(pageNumber, pageSize));

        if (geoPage.isEmpty()) {
            return List.of();
        }

        //2. mongoDB 결과에서 sotreId 추출 및 거리 정보 매핑
        //가게 ID: key, 나와의 거리: value로 저장
        Map<Long, Double> distanceMap = geoPage.getContent().stream()
                .collect(Collectors.toMap(
                        result -> result.getContent().getStoreId(),
                        result -> result.getDistance().getValue() * 1000
                ));

        List<Long> storeIds = geoPage.getContent().stream()
                .map(result -> result.getContent().getStoreId())
                .toList();


        //3. MySQL에서 상세 정보 조회(MongoDB에서 찾은 ID 기준)
        var stores = storeRepository.findNearbyStores(storeIds);

        //4. DTO 변환 및 매핑
        return stores.stream()
                .map(store -> {
                    NearbyResponse response = modelMapper.map(store, NearbyResponse.class);
                    response.setStoreId(store.getId());

                    //소수점 버림
                    Double exactDistance = distanceMap.get(store.getId());
                    if (exactDistance != null) {
                        response.setDistance(exactDistance.intValue());
                    }

                    //썸네일 설정
                    if (store.getThumbnails() != null) {
                        List<StoreThumbnailDto> thumbnailDtos = store.getThumbnails().stream()
                                .map(t -> modelMapper.map(t, StoreThumbnailDto.class))
                                .toList();
                        response.setThumbnails(thumbnailDtos);
                    }

                    //찜 여부
                    response.setIsDibs(wishStoreRepository.existsByStore_IdAndUser_id(store.getId(), userId));
                    return response;
                })
                .toList();
    }
}
