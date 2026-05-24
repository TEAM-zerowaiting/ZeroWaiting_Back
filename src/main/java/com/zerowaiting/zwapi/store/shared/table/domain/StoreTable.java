package com.zerowaiting.zwapi.store.shared.table.domain;

import com.zerowaiting.zwapi.global.enums.TableType;
import com.zerowaiting.zwapi.store.manager.storeMgmt.domain.Store;
import com.zerowaiting.zwapi.store.manager.tableMgmt.dto.StoreTableDto;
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

    @Column(nullable = false, name = "location_col")
    private Integer col;

    @Column(nullable = false, name = "location_row")
    private Integer row;

    @Column(nullable = false)
    private Integer tableCapacity;

    private Integer minimumOrderAmount;

    @Column(nullable = false)
    private Boolean isActive;

    @Column(nullable = false)
    private TableType tableType;

    @CreatedDate
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(nullable = false)
    private LocalDateTime updatedAt;

    public void updateTable(StoreTableDto dto) {
        this.tableNumber = dto.getTableNumber();
        this.tableName = dto.getTableName();
        this.col = dto.getCol();
        this.row = dto.getRow();
        this.tableCapacity = dto.getTableCapacity();
        this.minimumOrderAmount = dto.getMinimumOrderAmount();
        this.isActive = dto.getIsActive();
        this.tableType = dto.getType();
        this.updatedAt = LocalDateTime.now();
    }
}

