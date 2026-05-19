package com.zerowaiting.zwapi.store.shared.openingTime;

import com.zerowaiting.zwapi.store.manager.storeMgmt.domain.Store;
import com.zerowaiting.zwapi.store.shared.openingTime.domain.StoreOpeningHours;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.DayOfWeek;
import java.util.List;

public interface StoreOpeningHoursRepository extends JpaRepository<StoreOpeningHours, Long> {
    StoreOpeningHours findByStoreAndDayOfWeek(Store store, DayOfWeek dayOfWeek);

    List<StoreOpeningHours> findByStore(Store store);
}
