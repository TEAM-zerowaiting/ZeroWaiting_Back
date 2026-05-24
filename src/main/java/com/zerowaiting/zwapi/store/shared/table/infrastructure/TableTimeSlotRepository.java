package com.zerowaiting.zwapi.store.shared.table.infrastructure;

import com.zerowaiting.zwapi.global.scheduler.timeslot.TableTimeSlot;
import com.zerowaiting.zwapi.global.scheduler.timeslot.TableTimeSlotId;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface TableTimeSlotRepository extends JpaRepository<TableTimeSlot, TableTimeSlotId> {
    // 하루치 추가

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select tts from TableTimeSlot tts where tts.storeTable.id = :tableId and (tts.id.dateTime between :startTime and :endTime)")
    List<TableTimeSlot> findByTableIdAndDateTimeBetween(@Param("tableId") Long tableId,
                                                        @Param("startTime") LocalDateTime startTime,
                                                        @Param("endTime") LocalDateTime endTime);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select tts from TableTimeSlot tts where tts.storeTable.id = :tableId and (tts.id.dateTime between :startTime and :endTime)")
    List<TableTimeSlot> findAllByStoreTableIdAndDateTime(@Param("tableId") Long tableId,
                                                         @Param("startTime") LocalDateTime startTime,
                                                         @Param("endTime") LocalDateTime endTime);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select tts from TableTimeSlot tts where tts.storeTable.id = :tableId and (tts.isActive = -1L or tts.isActive = 0L)")
    List<TableTimeSlot> deleteAllByStoreTableIdAndIsActive(@Param("tableId") Long tableId);

    @Modifying(clearAutomatically = true)
    @Query("DELETE FROM TableTimeSlot tts WHERE tts.isActive = 0L and tts.id.dateTime < :threshold")
    int deleteExpiredTimeSlot(@Param("time") LocalDateTime threshold);

    long countByIdDateTimeBetween(LocalDateTime dateTimeAfter, LocalDateTime dateTimeBefore);

    @Query("select tts from TableTimeSlot tts where tts.storeTable.id = :id and tts.isActive != 0L")
    List<TableTimeSlot> findAllByStoreTableIdAndIsActive(@Param("id") Long id);

    @Query("select tts from TableTimeSlot tts where tts.id in :ids")
    List<TableTimeSlot> findAllByIds(@Param("ids") List<TableTimeSlotId> ids);
}