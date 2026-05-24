package com.zerowaiting.zwapi.store.shared.openingTime.domain;

import com.zerowaiting.zwapi.store.manager.openingTimeMgmt.dto.StoreOpeningHourDto;
import com.zerowaiting.zwapi.store.manager.storeMgmt.domain.Store;
import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.sql.Time;
import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Entity
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EntityListeners(AuditingEntityListener.class)
public class StoreOpeningHours {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "store_opening_hours_id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "store_id", nullable = false)
    private Store store;

    @Column(nullable = false)
    private DayOfWeek dayOfWeek;

    @Column(nullable = false)
    private Boolean isClosed;

    @Column(nullable = false)
    private LocalTime openTime;

    @Column(nullable = false)
    private LocalTime closeTime;

    @Column(nullable = false)
    private LocalTime breakStart;

    @Column(nullable = false)
    private LocalTime breakEnd;

    @Column(nullable = false)
    private LocalTime lastOrderTime;

    @CreatedDate
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(nullable = false)
    private LocalDateTime updatedAt;

    public void updateOpeningHours(StoreOpeningHourDto dto) {
        this.dayOfWeek = dto.getDayOfWeek();
        this.isClosed = dto.getIsClosed();
        this.openTime = dto.getOpenTime();
        this.closeTime = dto.getCloseTime();
        this.breakStart = dto.getBreakStart();
        this.breakEnd = dto.getBreakEnd();
        this.lastOrderTime = dto.getLastOrderTime();
        this.updatedAt = LocalDateTime.now();
    }
}
