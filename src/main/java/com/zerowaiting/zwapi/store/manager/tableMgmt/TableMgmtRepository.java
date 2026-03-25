package com.zerowaiting.zwapi.store.manager.tableMgmt;

import com.zerowaiting.zwapi.store.shared.table.domain.StoreTable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TableMgmtRepository extends JpaRepository<StoreTable, Long> {
    List<StoreTable> findByStoreId (Long id);
}
