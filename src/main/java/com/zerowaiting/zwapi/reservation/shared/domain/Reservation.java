package com.zerowaiting.zwapi.reservation.shared.domain;

import com.zerowaiting.zwapi.member.user.shared.domain.User;
import com.zerowaiting.zwapi.store.manager.storeMgmt.domain.Store;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder
@Table(name = "reservation")
public class Reservation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "reservation_id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "store_id", nullable = false)
    private Store store;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "store_table_id", nullable = false)
    private Table table;

    @Column(name = "reserve_date_time", nullable = false)
    private LocalDateTime dateTime;

    @Column(name = "occupied_time", nullable = false)
    private Integer occupiedTime;

    @Column(name = "headcount", nullable = false)
    private Integer headcount;

    @Enumerated(EnumType.STRING)
    @Column(name = "reservation_status", nullable = false)
    private ReservationStatus status;

    @Column(name = "status_reason")
    private String statusReason;

    @Builder.Default
    @Column(name = "user_delete", nullable = false)
    private Boolean userDelete = false;

    @Builder.Default
    @Column(name = "manager_delete", nullable = false)
    private Boolean managerDelete = false;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    public void updateStatus(ReservationStatus status, String statusReason) {
        this.status = status;
        this.statusReason = statusReason;
    }
}
