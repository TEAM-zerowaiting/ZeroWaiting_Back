package com.zerowaiting.zwapi.store.manager.storeMgmt.infrastructures;

import com.zerowaiting.zwapi.store.manager.storeMgmt.domain.Store;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface StoreRepository extends JpaRepository<Store, Long>, StoreRepositoryCustom {
    Optional<Store> findByManagerId(Long id);
    Boolean existsStoreByName(String businessName);
    List<Store> findTop5ByNameContainingIgnoreCase(String name);
}
