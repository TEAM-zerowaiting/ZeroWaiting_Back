package com.zerowaiting.zwapi.store.shared.store.dto;

//import jakarta.persistence.*;
//import lombok.*;
//import org.hibernate.annotations.CreationTimestamp;
//import org.hibernate.annotations.UpdateTimestamp;
//
//import java.time.LocalDateTime;
//
//@Entity
//@Getter
//@NoArgsConstructor(access = AccessLevel.PROTECTED)
//@AllArgsConstructor
//@Builder
//@Table(name="store")
public class Store {
//
//    @Id
//    // 💡 AUTO_INCREMENT 설정: GenerationType.IDENTITY가 DB의 Auto Increment를 의미합니다.
//    @GeneratedValue(strategy = GenerationType.IDENTITY)
//    @Column(name="store_id")
//    private Long id;
//
//    // TODO: 매니저(사장님) 외래키(FK) 연관관계 매핑 필요 (manager_id)
//    // @ManyToOne(fetch = FetchType.LAZY)
//    // @JoinColumn(name = "manager_id", nullable = false)
//    // private Manager manager;
//
//    // 💡 UNIQUE 제약조건 추가
//    @Column(name = "store_name", nullable = false, unique = true)
//    private String name;
//
//    @Column(name = "store_address", nullable = false)
//    private String address;
//
//    @Column(name = "store_address_detail", nullable = false)
//    private String addressDetail;
//
//    @Column(name = "store_intro", nullable = false)
//    private String intro;
//
//    @Column(name = "store_explanation", nullable = false)
//    private String explanation;
//
//    // 💡 UNIQUE 제약조건 추가
//    @Column(name = "store_phone_number", nullable = false, unique = true)
//    private String phoneNumber;
//
//    // 주의: Enum 타입은 구체적인 Enum 클래스를 만들고 @Enumerated(EnumType.STRING)을 붙여주는 것이 좋습니다.
//    @Column(name = "store_category", nullable = false)
//    private String category;
//
//    @Column(name = "store_note")
//    private String note;
//
//    @Column(name = "store_discount_event")
//    private String discountEvent;
//
//    @Column(name = "close_date")
//    private String closeDate;
//
//    // 💡 명세서의 default: false 반영
//    @Builder.Default
//    @Column(name = "shop_is_active", nullable = false)
//    private Boolean isActive = false;
//
//    @CreationTimestamp
//    @Column(name = "created_at", nullable = false, updatable = false)
//    private LocalDateTime createAt;
//
//    @UpdateTimestamp
//    @Column(name = "updated_at", nullable = false)
//    private LocalDateTime updateAt;
}