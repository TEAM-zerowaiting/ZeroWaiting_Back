package com.zerowaiting.zwapi.global.scheduler.timeslot;

import com.zerowaiting.zwapi.store.shared.table.domain.StoreTable;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@Entity
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EntityListeners(AuditingEntityListener.class)
public class TableTimeSlot {
    @EmbeddedId
    private TableTimeSlotId id;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("storeTableId")
    @JoinColumn(name = "store_table_id", nullable = false, foreignKey = @ForeignKey(ConstraintMode.NO_CONSTRAINT))
    private StoreTable storeTable;

    @Builder.Default
    @Column(nullable = false)
    private Long isActive = 0L;

    @CreatedDate
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(nullable = false)
    private LocalDateTime updatedAt;

    public static TableTimeSlot of(StoreTable storeTable, LocalDateTime dateTime) {
        return TableTimeSlot.builder()
                .id(new TableTimeSlotId(storeTable.getId(), dateTime))
                .storeTable(storeTable)
                .isActive(0L)
                .build();
    }
}
