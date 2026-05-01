package com.zerowaiting.zwapi.store.manager.tableMgmt.dto;

import com.zerowaiting.zwapi.store.shared.table.domain.StoreTableReservation;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

public interface TableReservationRepository extends JpaRepository<StoreTableReservation, Long> {
    // 하루치 추가

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select str from StoreTableReservation str where str.storeTable.id = :tableId and (str.dateTime between :startTime and :endTime)")
    List<StoreTableReservation> findByTableIdAndDateTimeBetween(@Param("tableId") Long tableId,
                                                                @Param("startTime") LocalDateTime startTime,
                                                                @Param("endTime") LocalDateTime endTime);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select str from StoreTableReservation str where str.storeTable.id = :tableId and (str.dateTime between :startTime and :endTime)")
    List<StoreTableReservation> findAllByStoreTableIdAndDateTime(@Param("tableId") Long tableId,
                                                                 @Param("startTime") LocalDateTime startTime,
                                                                 @Param("endTime") LocalDateTime endTime);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select str from StoreTableReservation str where str.storeTable.id = :tableId and (str.isActive = -1L or str.isActive = 0L)")
    List<StoreTableReservation> deleteAllByStoreTableIdAndIsActive(@Param("tableId") Long tableId);
}