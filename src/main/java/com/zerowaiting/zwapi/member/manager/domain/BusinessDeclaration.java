package com.zerowaiting.zwapi.member.manager.domain;


import com.zerowaiting.zwapi.global.util.img.Imageable;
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

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity // DB 테이블과 매핑되는 엔티티, JPA가 관리, 영속성 컨텍스트에서 관리
@Data // lombok. getter/setter 등 자동 생성
@Builder // builder 패턴 자동 생성
@NoArgsConstructor // 기본 생성자
@AllArgsConstructor // 모든 필드값 대입하는 생성자
@EntityListeners(AuditingEntityListener.class)
@Table(
    name="business_declaration",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "businessDeclarationUnique",
            columnNames = {
                "registered_address",
                "business_number"
            }
        )
    }
)
public class BusinessDeclaration implements Imageable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "business_declaration_id")
    private Long id;

    @OneToOne
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn(name = "manager_id")
    private Manager manager;

    private String corporationName;

    private String corporationNumber;

    @Column(nullable = false)
    private String representativeName;

    @Column(nullable = false)
    private LocalDate dateOfBirth;

    @Column(nullable = false)
    private String businessName;

    @Column(nullable = false)
    private String zoneCode;

    @Column(nullable = false)
    private String registeredAddress;

    @Column(nullable = false)
    private String registeredAddressDetail;

    @Column(nullable = false)
    private Float businessArea;

    @Column(nullable = false)
    private String typeOfBusiness;

    @Column(nullable = false)
    private String formOfBusiness;

    @Column(nullable = false)
    private LocalDate latestDeclarationDate;

    @Column(nullable = false)
    private String imgName;

    @Column(nullable = false)
    private String imgPath;

    @Column(nullable = false)
    private String businessNumber;

    @CreatedDate
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(nullable = false)
    private LocalDateTime updatedAt;


    @Override
    public String getImgName() {
        return imgName;
    }

    @Override
    public String getImgPath() {
        return imgPath;
    }
}
