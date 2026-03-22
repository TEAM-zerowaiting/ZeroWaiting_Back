package com.zerowaiting.zwapi.store.manager.storeMgmt.infrastructures;

import com.zerowaiting.zwapi.store.manager.storeMgmt.domain.StorePaymentMethod;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface StorePaymentMethodRepository extends JpaRepository<StorePaymentMethod, Long> {
    List<StorePaymentMethod> findByStoreId(Long id);
}
