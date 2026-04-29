package com.zerowaiting.zwapi.store.user.search;

import com.zerowaiting.zwapi.store.manager.storeMgmt.infrastructures.StoreRepository;
import com.zerowaiting.zwapi.store.user.search.dto.RequirementsRequest;
import com.zerowaiting.zwapi.store.user.search.dto.RequirementsResponse;
import com.zerowaiting.zwapi.store.user.wish.WishStoreRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static com.zerowaiting.zwapi.global.util.identity.CheckRole.checkUser;
import static com.zerowaiting.zwapi.global.util.identity.IdentityGetterUtil.getIdentityInfo;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SearchStoreService {
    private final StoreRepository storeRepository;
    private final WishStoreRepository wishStoreRepository;
    private final ModelMapper modelMapper;

    public List<RequirementsResponse> searchStores(RequirementsRequest request, Long prev) {
        checkUser();
        Long userId = getIdentityInfo().getId();

        try{
            //1. QueryDSL 동적 쿼리 호출하여 조건에 맞는 가게들 가가졍ㅁ
            var stores = storeRepository.findStoresByDynamicQuery(request, prev);

            //2. RequirementsResponse DTO로 변환
            return stores.stream()
                    .map(store->{
                        //이름이 일치하는 기본 필드들 자동 매핑
                        RequirementsResponse response = modelMapper.map(store, RequirementsResponse.class);

                        // 2. 이름이 다르거나(id -> storeId) null 처리가 필요한 부분 수동 세팅
                        response.setStoreId(store.getId());
                        response.setTodayOpeningTime(null);
                        response.setEvent(null);

                        //찜 여부 확인
                        boolean isDibs = wishStoreRepository.existsByStore_IdAndUser_id(store.getId(), userId);
                        response.setIsDibs(isDibs);

                        //거리 계산 로직
                        Integer distance = null;
                        if (Boolean.TRUE.equals(request.getAroundMe())
                                && request.getLatitude() != null
                                && request.getLongitude() != null) {
                            // TODO: 위도/경도 기반 거리 계산 로직 (예: Haversine 공식) 적용 필요
                            // distance = calculateDistance(request.getLatitude(), request.getLongitude(), store.getLat(), store.getLng());
                        }
                        response.setDistance(distance);

                        return response;
                    })
                    .toList();

        } catch (Exception e) {
            throw new IllegalStateException("불러오기에 실패했습니다.");
        }
    }

}
