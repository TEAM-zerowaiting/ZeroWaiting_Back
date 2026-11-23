package com.zerowaiting.zwapi.store.manager.storeMgmt.infrastructures;

import com.zerowaiting.zwapi.store.manager.storeMgmt.domain.StoreAmenity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface StoreAmenityRepository extends JpaRepository<StoreAmenity, Long> {
    List<StoreAmenity> findByStoreId(Long id);
}
