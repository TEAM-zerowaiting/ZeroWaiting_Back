package com.zerowaiting.zwapi.store.manager.tableMgmt;

import com.zerowaiting.zwapi.store.shared.table.domain.StoreFacility;
import com.zerowaiting.zwapi.store.shared.table.domain.StoreTable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FacilityMgmtRepository extends JpaRepository<StoreFacility, Long> {
    List<StoreFacility> findByStoreId(Long storeId);
}
