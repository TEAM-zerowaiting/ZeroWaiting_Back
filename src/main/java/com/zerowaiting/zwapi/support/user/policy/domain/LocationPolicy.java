package com.zerowaiting.zwapi.support.user.policy.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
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
public class LocationPolicy {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "location_inquiry_id")
    private Long id;

    @Column(name = "location_inquiry_number", nullable = false)
    private Integer number;

    @Column(name = "location_inquiry_title", nullable = false)
    private String title;

    @Column(name = "location_inquiry_text", nullable = false)
    private String text;

    @Column(name = "location_inquiry_imgName")
    private String imgName;

    @Column(name = "location_inquiry_imgPath")
    private String imgPath;

    @CreatedDate
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(nullable = false)
    private LocalDateTime updatedAt;
}
