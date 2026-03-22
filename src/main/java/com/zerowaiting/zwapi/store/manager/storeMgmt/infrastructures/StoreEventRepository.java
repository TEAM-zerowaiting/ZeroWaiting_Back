package com.zerowaiting.zwapi.store.manager.storeMgmt.infrastructures;

import com.zerowaiting.zwapi.store.manager.storeMgmt.domain.StoreDiscountEvent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface StoreEventRepository extends JpaRepository<StoreDiscountEvent, Long> {
    List<StoreDiscountEvent> findByStoreId(Long id);
}
