package com.zerowaiting.zwapi.store.user.wish;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface WishStoreRepository extends JpaRepository<Wish, Long> {
    //이미 해당 유저가 찜한 내역이 있는지 확인
    boolean existsByStore_IdAndUser_id(Long storeId, Long userId);
    Optional<Wish> findByStoreIdAndUserId(Long storeId, Long userId);

    //유저가 찜한 찜 내역 전체를 최신순으로 가져옴
    List<Wish> findByUserIdOrderByCreatedAtDesc(Long userId);

    // 특정 가게가 받은 총 찜 개수 (dibsCount)
    int countByStoreId(Long storeId);

    List<Wish> findByUserId(Long userId);
}
