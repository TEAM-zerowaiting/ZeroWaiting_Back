package com.zerowaiting.zwapi.store.manager.openingTimeMgmt;

import com.zerowaiting.zwapi.store.shared.openingTime.domain.StoreOpeningHours;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OpeningHourMgmtRepository extends JpaRepository<StoreOpeningHours, Long> {
    List<StoreOpeningHours> findByStoreId(Long id);
}
