package com.zerowaiting.zwapi.store.manager.openingTimeMgmt;

import com.zerowaiting.zwapi.store.manager.storeMgmt.domain.Store;
import com.zerowaiting.zwapi.store.shared.openingTime.domain.StoreOpeningHours;
import io.lettuce.core.dynamic.annotation.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.DayOfWeek;
import java.util.List;
import java.util.Optional;

public interface OpeningHourMgmtRepository extends JpaRepository<StoreOpeningHours, Long> {
    List<StoreOpeningHours> findByStoreId(Long id);
    @Query("SELECT oh FROM StoreOpeningHours oh JOIN FETCH oh.store WHERE oh.dayOfWeek = :dayOfWeek")
    List<StoreOpeningHours> findAllByDayOfWeek(@Param("dayOfWeek") DayOfWeek dayOfWeek);}
