package com.zerowaiting.zwapi.store.manager.storeMgmt.domain;

import com.zerowaiting.zwapi.global.enums.StoreCategoryEnum;
import com.zerowaiting.zwapi.member.manager.domain.Manager;
import com.zerowaiting.zwapi.store.shared.menu.domain.Menu;
import com.zerowaiting.zwapi.store.shared.openingTime.domain.StoreOpeningHours;
import com.zerowaiting.zwapi.store.shared.table.domain.StoreTable;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EntityListeners(AuditingEntityListener.class)
public class Store {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "store_id")
    private Long id;

    @OneToOne
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn(name = "manager_id")
    private Manager manager;

    @OneToMany(mappedBy = "store", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<StoreSubCategory> subCategoryList;

    @OneToMany(mappedBy = "store", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<StoreThumbnail> storeThumbnailList;

    @OneToMany(mappedBy = "store", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<StorePaymentMethod> storePaymentMethodList;

    @OneToMany(mappedBy = "store", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<StoreAmenity> storeAmenityList;

    @OneToMany(mappedBy = "store", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<StoreDiscountEvent> storeDiscountEventList;

    @OneToMany(mappedBy = "store", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Menu> storeMenuList;

    @OneToMany(mappedBy = "store", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<StoreOpeningHours> storeOpeningHoursList;

    @OneToMany(mappedBy = "store", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<StoreTable> storeTableList;

    @Column(name = "store_name", nullable = false, unique = true)
    private String name;

    @Column(name = "store_address", nullable = false)
    private String address;

    @Column(name = "store_address_detail")
    private String addressDetail;

    @Column(name = "store_intro")
    private String intro;

    @Column(name = "store_explanation")
    private String explanation;

    @Column(name = "store_phone_number", unique = true)
    private String phoneNumber;

    @Column(name = "store_main_category")
    private StoreCategoryEnum mainCategory;

    @Column(name = "store_note")
    private String note;

    @Column(name = "store_discountEvent")
    private String discountEvent;

    @Column(name = "store_closeDate")
    private String closeDate;

    @Builder.Default
    @Column(name = "store_isActive", nullable = false)
    private Boolean isActive = false;

    @CreatedDate
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(nullable = false)
    private LocalDateTime updatedAt;
}
