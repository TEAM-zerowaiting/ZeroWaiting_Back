package com.zerowaiting.zwapi.member.user.shared.domain;

import com.zerowaiting.zwapi.global.enums.RoleType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.ColumnDefault;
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
@Table(
    name="users",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "oauthUnique",
            columnNames = {
                "provider_id",
                "provider"
            }
        )
    }
)
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "user_id")
    private Long id;

    @Column(nullable = false, unique = true)
    private String nickname;

    @Column(nullable = false, unique = true, name = "user_email")
    private String email;

    @Column(unique = true, name = "user_phone_number")
    private String phoneNumber;

    @Builder.Default
    @Column(nullable = false)
    private Boolean isIntro = false;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RoleType role = RoleType.ROLE_USER;

    @Column(name = "user_refresh_token")
    private String refreshToken;

    private String providerId;

    @Column(nullable = false)
    private String provider;

    @CreatedDate
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(nullable = false)
    private LocalDateTime updatedAt;
}
