package com.zerowaiting.zwapi.member.admin.password;

import com.zerowaiting.zwapi.member.admin.Admin;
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

@Entity // DB 테이블과 매핑되는 엔티티, JPA가 관리, 영속성 컨텍스트에서 관리
@Data // lombok. getter/setter 등 자동 생성
@Builder
@NoArgsConstructor // 기본 생성자
@AllArgsConstructor // 모든 필드값 대입하는 생성자
@EntityListeners(AuditingEntityListener.class)
public class AdminPassword {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "admin_password_id")
    private Long id;

    @OneToOne
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn(name = "admin_id")
    private Admin admin;

    @Column(name = "admin_password_hashed", nullable = false, unique = true)
    private String passwordHashed;

    @CreatedDate
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(nullable = false)
    private LocalDateTime updatedAt;

}
