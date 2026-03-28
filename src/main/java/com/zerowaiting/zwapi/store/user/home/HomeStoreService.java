package com.zerowaiting.zwapi.store.user.home;


import com.zerowaiting.zwapi.store.manager.storeMgmt.domain.StoreThumbnail;
import com.zerowaiting.zwapi.store.manager.storeMgmt.infrastructures.StoreThumbnailRepository;
import com.zerowaiting.zwapi.store.user.home.dto.EventStoreResponse;
import com.zerowaiting.zwapi.store.user.home.dto.NewStoreResponse;
import com.zerowaiting.zwapi.store.user.home.dto.RecentStoreResponse;
import com.zerowaiting.zwapi.store.user.home.dto.StoreByPriceResponse;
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
public class HomeStoreService {
    private final HomeStoreRepository homeStoreRepository;
    private final ModelMapper modelMapper;
    private final StoreThumbnailRepository thumbnailRepository;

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
