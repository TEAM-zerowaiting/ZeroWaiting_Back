package com.zerowaiting.zwapi.store.manager.storeMgmt.infrastructures;

import com.zerowaiting.zwapi.store.manager.storeMgmt.domain.StoreSubCategory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface StoreSubCategoryRepository extends JpaRepository<StoreSubCategory, Long> {
    List<StoreSubCategory> findByStoreId(Long id);
}
