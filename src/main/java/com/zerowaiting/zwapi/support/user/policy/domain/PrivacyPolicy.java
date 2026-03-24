package com.zerowaiting.zwapi.support.user.policy.domain;

import com.zerowaiting.zwapi.member.user.shared.domain.User;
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

@Entity
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EntityListeners(AuditingEntityListener.class)
public class PrivacyPolicy {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "privacy_inquiry_id")
    private Long id;

    @Column(name = "privacy_inquiry_number", nullable = false)
    private Integer number;

    @Column(name = "privacy_inquiry_title", nullable = false)
    private String title;

    @Column(name = "privacy_inquiry_text", nullable = false)
    private String text;

    @Column(name = "privacy_inquiry_imgName")
    private String imgName;

    @Column(name = "privacy_inquiry_imgPath")
    private String imgPath;

    @CreatedDate
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(nullable = false)
    private LocalDateTime updatedAt;
}
