package com.zerowaiting.zwapi.store.manager.tableMgmt;

import com.zerowaiting.zwapi.store.shared.table.domain.StoreTable;
import com.zerowaiting.zwapi.store.shared.table.domain.TableTimeSlot;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface TableMgmtRepository extends JpaRepository<StoreTable, Long> {
    List<StoreTable> findByStoreId (Long id);

    @Query("SELECT st FROM StoreTable st JOIN FETCH st.store")
    List<StoreTable> findAllWithStore();
}
