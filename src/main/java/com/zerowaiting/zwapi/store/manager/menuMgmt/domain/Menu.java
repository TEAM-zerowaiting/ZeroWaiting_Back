package com.zerowaiting.zwapi.store.manager.menuMgmt.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "menu")
public class Menu
{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "menu_id")
    private Long id;

    @Column(name = "store_id", nullable = false)
    private Long storeId;

    @Column(name = "menu_img_name")
    private String imgName;

    @Column(name = "menu_img_path")
    private String imgPath;

    @Column(name = "dish_category", nullable = false)
    private String dishCategory;

    @Column(name = "classification")
    private String classification;

    @Column(name = "menu_name", nullable = false) // 'name'이 아니라 'menu_name'으로 매핑
    private String name;

    @Column(name = "menu_price", nullable = false) // 'price'가 아니라 'menu_price'로 매핑
    private Integer price;

    @Column(name = "signature_dish", nullable = false)
    private boolean signatureDish;

    @Column(name = "recommended_dish", nullable = false)
    private boolean recommendedDish;

    @Column(name = "time_attack", nullable = false)
    private boolean timeAttack;

    @Column(name = "discount_percent")
    private Integer discountPercent;

    @Column(name = "time_limit")
    private Integer timeLimit;

//    @CreationTimestamp
//    @Column(name = "created_at", nullable = false, updatable = false)
//    private LocalDateTime createAt;
//
//    @UpdateTimestamp
//    @Column(name = "updated_at", nullable = false)
//    private LocalDateTime updateAt;

    public void update(String dishCategory, String classification, String name, Integer price,
                       String imgName, String imgPath, boolean signatureDish,
                       boolean recommendedDish, boolean timeAttack, Integer discountPercent, Integer timeLimit) {
        this.dishCategory = dishCategory;
        this.classification = classification;
        this.name = name;
        this.price = price;
        this.imgName = imgName;
        this.imgPath = imgPath;
        this.signatureDish = signatureDish;
        this.recommendedDish = recommendedDish;
        this.timeAttack = timeAttack;
        this.discountPercent = discountPercent;
        this.timeLimit = timeLimit;
    }


//    public void update(String name, Long price, String description, String imageUrl){
//        this.name = name;
//        this.price = price;
//        this.description = description;
//        this.imageUrl = imageUrl;
//    }
}
