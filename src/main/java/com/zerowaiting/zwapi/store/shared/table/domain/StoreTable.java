package com.zerowaiting.zwapi.store.shared.table.domain;

import com.zerowaiting.zwapi.store.manager.storeMgmt.domain.Store;
import com.zerowaiting.zwapi.store.manager.tableMgmt.dto.StoreTableDto;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.boot.jackson.autoconfigure.JacksonProperties;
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
public class StoreTable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "store_table_id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "store_id", nullable = false)
    private Store store;

    @Column(nullable = false)
    private Integer tableNumber;

    private String tableName;

    @Column(nullable = false)
    private Integer startX;

    @Column(nullable = false)
    private Integer startY;

    @Column(nullable = false)
    private Integer endX;

    @Column(nullable = false)
    private Integer endY;

    @Column(nullable = false)
    private Integer tableCapacity;

    @Builder.Default
    @Column(nullable = false)
    private Boolean isActive = true;

    @CreatedDate
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(nullable = false)
    private LocalDateTime updatedAt;

    public void updateTable(StoreTableDto dto) {
        this.tableNumber = dto.getTableNumber();
        this.tableName = dto.getTableName();
        this.startX = dto.getStartX();
        this.startY = dto.getStartY();
        this.endX = dto.getEndX();
        this.endY = dto.getEndY();
        this.tableCapacity = dto.getTableCapacity();
        this.isActive = dto.getIsActive();
        this.updatedAt = LocalDateTime.now();
    }
}

