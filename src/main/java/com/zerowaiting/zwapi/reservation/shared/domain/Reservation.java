package com.zerowaiting.zwapi.reservation.shared.domain;

import com.zerowaiting.zwapi.global.enums.ReservationStatus;
import com.zerowaiting.zwapi.member.user.shared.domain.User;
import com.zerowaiting.zwapi.payment.user.Payment;
import com.zerowaiting.zwapi.store.manager.storeMgmt.domain.Store;
import com.zerowaiting.zwapi.store.shared.table.domain.StoreTable;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;
import org.hibernate.annotations.UpdateTimestamp;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder
@EntityListeners(AuditingEntityListener.class)
public class Reservation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "reservation_id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @OnDelete(action = OnDeleteAction.NO_ACTION)
    @JoinColumn(name = "store_id", nullable = false)
    private Store store;

    @ManyToOne(fetch = FetchType.LAZY)
    @OnDelete(action = OnDeleteAction.NO_ACTION)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @OnDelete(action = OnDeleteAction.NO_ACTION)
    @JoinColumn(name = "store_table_id", nullable = false)
    private StoreTable table;

    @Column(name = "reserve_date_time", nullable = false)
    private LocalDateTime dateTime;

    @Column(nullable = false)
    private Integer occupiedTime;

    @Column(nullable = false)
    private Integer headcount;

    @Enumerated(EnumType.STRING)
    @Column(name = "reservation_status", nullable = false)
    private ReservationStatus status;

    private String statusReason;

    @Builder.Default
    @Column(nullable = false)
    private Boolean userDelete = false;

    @Builder.Default
    @Column(nullable = false)
    private Boolean managerDelete = false;

    @CreatedDate
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @OneToMany(mappedBy = "reservation", fetch = FetchType.LAZY)
    private List<ReserveMenu> reserveMenus;

    @OneToOne(mappedBy = "reservation", fetch = FetchType.LAZY)
    private Payment payment;

    public void updateStatus(ReservationStatus status, String statusReason) {
        this.status = status;
        this.statusReason = statusReason;
        this.updatedAt = LocalDateTime.now();
    }

    public void deleteByUser(){
        this.userDelete = true;
        this.updatedAt = LocalDateTime.now();
    }
}
