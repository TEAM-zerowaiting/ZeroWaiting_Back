package com.zerowaiting.zwapi.store.manager.storeMgmt.infrastructures;

import com.zerowaiting.zwapi.store.manager.storeMgmt.domain.Store;
import com.zerowaiting.zwapi.store.user.search.SearchStoreRepositoryCustom;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface StoreRepository extends JpaRepository<Store, Long>, SearchStoreRepositoryCustom {
    Optional<Store> findByManagerId(Long id);
    Boolean existsStoreByName(String businessName);
}
