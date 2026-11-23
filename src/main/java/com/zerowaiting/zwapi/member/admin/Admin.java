package com.zerowaiting.zwapi.member.admin;

import com.zerowaiting.zwapi.global.enums.RoleType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@Builder
@Entity // DB 테이블과 매핑되는 엔티티, JPA가 관리, 영속성 컨텍스트에서 관리
@Data // lombok. getter/setter 등 자동 생성
@NoArgsConstructor // 기본 생성자
@AllArgsConstructor // 모든 필드값 대입하는 생성자
@EntityListeners(AuditingEntityListener.class)
public class Admin {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "admin_id")
    private Long id;

    @Column(name = "admin_name", nullable = false)
    private String name;

    @Column(name = "admin_email", nullable = false, unique = true)
    private String email;

    @Column(name = "admin_phone_number", nullable = false, unique = true)
    private String phoneNumber;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RoleType role = RoleType.ROLE_ADMIN;

    @Column(name = "admin_refresh_token")
    private String refreshToken;

    @CreatedDate
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(nullable = false)
    private LocalDateTime updatedAt;
}
