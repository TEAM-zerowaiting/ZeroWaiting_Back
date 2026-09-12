package com.zerowaiting.zwapi.store.shared.table.infrastructure;

import com.zerowaiting.zwapi.global.enums.TableType;
import com.zerowaiting.zwapi.store.manager.storeMgmt.domain.Store;
import com.zerowaiting.zwapi.store.shared.table.domain.StoreTable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface StoreTableRepository extends JpaRepository<StoreTable, Long> {
    List<StoreTable> findByStore(Store store);
    List<StoreTable> findByStoreAndTableType(Store store, TableType tableType);
}
