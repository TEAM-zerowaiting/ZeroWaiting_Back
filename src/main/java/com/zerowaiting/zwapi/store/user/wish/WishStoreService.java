package com.zerowaiting.zwapi.store.user.wish;

import com.zerowaiting.zwapi.global.exception.NotFoundException;
import com.zerowaiting.zwapi.member.user.shared.domain.User;
import com.zerowaiting.zwapi.member.user.shared.infrasturctures.UserRepository;
import com.zerowaiting.zwapi.store.manager.storeMgmt.domain.Store;
import com.zerowaiting.zwapi.store.manager.storeMgmt.domain.StoreAmenity;
import com.zerowaiting.zwapi.store.manager.storeMgmt.domain.StoreThumbnail;
import com.zerowaiting.zwapi.store.manager.storeMgmt.infrastructures.StoreAmenityRepository;
import com.zerowaiting.zwapi.store.manager.storeMgmt.infrastructures.StoreRepository;

import com.zerowaiting.zwapi.store.manager.storeMgmt.infrastructures.StoreThumbnailRepository;
import com.zerowaiting.zwapi.store.user.wish.dto.WishAllResponse;
import lombok.Builder;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static com.zerowaiting.zwapi.global.util.identity.CheckRole.checkUser;
import static com.zerowaiting.zwapi.global.util.identity.IdentityGetterUtil.getIdentityInfo;

@Service
@RequiredArgsConstructor
@Transactional
@Builder
public class WishStoreService {
    private final WishStoreRepository wishStoreRepository;
    private final StoreRepository storeRepository;
    private final UserRepository userRepository;
    private final StoreThumbnailRepository storeThumbnailRepository;
    private final StoreAmenityRepository storeAmenityRepository;

    //찜하기
    public void addWish(Long storeId) {
        checkUser();
        Long userId = getIdentityInfo().getId();

        Store store = storeRepository.findById(storeId)
                .orElseThrow(() -> new NotFoundException("존재하지 않는 가게입니다. id=" + storeId));
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("존재하지 않는 유저입니다. id=" + userId));

        //중복 찜 방지
        if (wishStoreRepository.existsByStore_IdAndUser_id(storeId, userId)) {
            throw new IllegalStateException("이미 찜한 가게입니다.");
        }

        try {
            //찜 객체 생성
            Wish wish = Wish.builder()
                    .store(store)
                    .user(user)
                    .build();

            wishStoreRepository.save(wish);
        } catch (Exception e) {
            throw new IllegalStateException("찜하기에 실패하였습니다.");
        }
    }

    //찜 해제
    public void removeWish(Long wishId){
        checkUser();
        Long userId = getIdentityInfo().getId();

        //DB에서 찜 내역 조회
        Wish wish = wishStoreRepository.findById(wishId)
                .orElseThrow(()->new NotFoundException("해당 찜 내역이 존재하지 않습니다."));

        try{
            //권한 확인(요청한 유저의 찜내역 맞는지)
            if(!wish.getUser().getId().equals(userId)){
                throw new IllegalStateException("해당 찜 내역을 삭제할 권한이 없습니다.");
            }
            wishStoreRepository.delete(wish);
        } catch (Exception e) {
            throw new IllegalStateException("찜해제 하기에 실패하였습니다.");
        }
    }

    //찜한 가게 목록 조회
    public List<WishAllResponse> getWishedStores() {
        checkUser();
        Long userId = getIdentityInfo().getId();

        try{
            return wishStoreRepository.findByUserIdOrderByCreatedAtDesc(userId)
                    .stream()
                    .map(wish->{
                        WishAllResponse response = new WishAllResponse();

                        response.setWishId(wish.getId());
                        response.setStoreId(wish.getStore().getId());
                        response.setStoreName(wish.getStore().getName());

                        //썸네일 이미지 수동 매핑
                        List<StoreThumbnail> thumbnails = storeThumbnailRepository.findByStoreId(wish.getStore().getId());
                        if(thumbnails != null && !thumbnails.isEmpty()){
                            StoreThumbnail repImg = thumbnails.getFirst();
                            response.setImgPath(repImg.getImgPath());
                        }else{
                            response.setImgPath("");
                        }

                        List<StoreAmenity> amenities = storeAmenityRepository.findByStoreId(wish.getStore().getId());
                        List<String> amenitiesStr = amenities.stream()
                                .map(StoreAmenity::getAmenity)
                                .toList();

                        response.setAmenities(amenitiesStr);
                        return response;
                    })
                    .toList();
        } catch (Exception e) {
            throw new IllegalStateException("찜한 가게 불러오기에 실패하였습니다.");
        }
    }

}
