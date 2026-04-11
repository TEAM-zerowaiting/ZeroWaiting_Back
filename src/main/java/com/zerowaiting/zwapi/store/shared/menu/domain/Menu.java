package com.zerowaiting.zwapi.store.shared.menu.domain;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.zerowaiting.zwapi.global.util.img.MainImageable;
import com.zerowaiting.zwapi.store.manager.storeMgmt.domain.Store;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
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
public class Menu implements MainImageable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "menu_id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "store_id", nullable = false)
    @JsonIgnore
    private Store store;

    @Column(name = "menu_img_name", nullable = false)
    private String imgName;

    @Column(name = "menu_img_path", nullable = false)
    private String imgPath;

    @Column(nullable = false)
    private String dishCategory;

    @Column(nullable = false)
    private String classification;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private Integer price;

    @Column(nullable = false)
    private boolean signatureDish;

    @Column(nullable = false)
    private boolean recommendedDish;

    @Builder.Default
    @Column(nullable = false)
    private boolean timeAttack = false;

    @Builder.Default
    @Column(nullable = false)
    private Integer discountPercent = 0;

    @Builder.Default
    @Column(nullable = false)
    private Integer timeLimit = 0;

    @Builder.Default
    @Column(nullable = false)
    private Boolean isActive = true;

    @CreatedDate
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @Override
    public String getMainImgName() {
        return getImgName();
    }

    @Override
    public String getMainImgPath() {
        return getImgPath();
    }
}
