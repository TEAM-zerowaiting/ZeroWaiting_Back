package com.zerowaiting.zwapi.store.user.wish;

import com.zerowaiting.zwapi.store.manager.storeMgmt.domain.Store;
import io.lettuce.core.dynamic.annotation.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface WishStoreRepository extends JpaRepository<Wish, Long> {
    //이미 해당 유저가 찜한 내역이 있는지 확인
    boolean existsByStore_IdAndUser_id(Long storeId, Long userId);

    //유저가 아이디로 찜한 가게 목록을 최신순으로 가져옴
    @Query("SELECT w.store FROM Wish w WHERE w.user.id = :userId ORDER BY w.createdAt DESC")
    List<Store> findWishStoreByUserId(@Param("userId") Long userId);
}
