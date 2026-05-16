package com.zerowaiting.zwapi.store.shared.table;

import com.zerowaiting.zwapi.store.shared.table.domain.StoreTable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface StoreTableRepository extends JpaRepository<StoreTable, Long> {
    List<StoreTable> findByStoreId(Long storeId);
}
