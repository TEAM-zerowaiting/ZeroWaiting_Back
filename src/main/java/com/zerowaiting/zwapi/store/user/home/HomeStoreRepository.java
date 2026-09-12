package com.zerowaiting.zwapi.store.user.home;


import com.zerowaiting.zwapi.store.manager.storeMgmt.domain.Store;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface HomeStoreRepository extends JpaRepository<Store, Long> {
    //타임어택 가게
    @Query("SELECT DISTINCT s FROM Store s " +
            "JOIN s.menus m " +
            "LEFT JOIN FETCH s.thumbnails " +
            "WHERE s.id IN :nearbyStoreIds " +
            "AND m.timeAttack = true " +
            "AND m.dishCategory = '메인 메뉴'")
    List<Store> findStoresWithTimeAttackMainMenu(@Param("nearbyStoreIds") List<Long> nearbyStoreIds);

    //새로 오픈한 가게
    //creat_at기준 내림차순 상위10개
    List<Store> findTop10ByOrderByCreatedAtDesc();

    //할인/이벤트 진행 가게
    List<Store> findByDiscountEventIsNotNull();

    //가격대별 가게(서브쿼리 조회)
    @Query("SELECT s FROM Store s WHERE s.id IN (" +
            "SELECT m.store.id FROM Menu m " +
            "GROUP BY m.store.id " +
            "HAVING AVG(m.price) BETWEEN :minPrice AND :maxPrice)")
    List<Store> findStoresByMenuPriceRange(@Param("minPrice") Integer minPrice, @Param("maxPrice") Integer maxPrice);

    //최근 방문 가게 조회(reservation 테이블 조회)
    @Query("SELECT r.store FROM Reservation r WHERE r.user.id = :userId AND r.status = 'USING_COMPLETED' ORDER BY r.updatedAt DESC")
    List<Store> findRecentVisitedStores(@Param("userId") Long userId);
}