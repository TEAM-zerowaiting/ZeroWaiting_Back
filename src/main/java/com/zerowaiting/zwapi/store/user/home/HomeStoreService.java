package com.zerowaiting.zwapi.store.user.home;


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

    //최근 방문 가게 목록 조회
    public List<RecentStoreResponse> getRecentStores() {
        checkUser();
        Long userId = getIdentityInfo().getId();
        try{
            return homeStoreRepository.findRecentVisitedStores(userId)
                    .stream()
                    .distinct() //중복제거
                    .limit(10)
                    .map(store->modelMapper.map(store, RecentStoreResponse.class))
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
                    .map(store->modelMapper.map(store, EventStoreResponse.class))
                    .toList();
        } catch (Exception e) {
            throw new IllegalStateException("할인/이벤트 가게 불러오기에 실패하였습니다.");
        }
    }

    //새로 오픈한 가게 리스트 조회
    public List<NewStoreResponse> getNewStores() {
        checkUser();
        try{
            return homeStoreRepository.findTop10ByOrderByCreateAtDesc()
                    .stream()
                    .map(store->modelMapper.map(store, NewStoreResponse.class))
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
                    .map(store->modelMapper.map(store, StoreByPriceResponse.class))
                    .toList();
        } catch (Exception e) {
            throw new IllegalStateException("가게 불러오기에 실패하였습니다.");
        }
    }
}
