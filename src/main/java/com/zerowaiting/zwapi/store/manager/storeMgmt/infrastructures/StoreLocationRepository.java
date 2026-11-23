package com.zerowaiting.zwapi.store.manager.storeMgmt.infrastructures;

import com.zerowaiting.zwapi.store.manager.storeMgmt.domain.StoreLocation;
import org.springframework.data.domain.Pageable;
import org.springframework.data.geo.Distance;
import org.springframework.data.geo.GeoPage;
import org.springframework.data.geo.Point;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface StoreLocationRepository extends MongoRepository<StoreLocation, String> {
    //mongoDB의 공간 검색 지원 기능
    //location을 기준으로 distance 반경 내의 데이터를 페이징하여 가져오고, 거리 정보까지 함께 반환
    GeoPage<StoreLocation> findByLocationNear(Point location, Distance distance, Pageable pageable);
    Optional<StoreLocation> findByStoreId(Long storeId);
}
