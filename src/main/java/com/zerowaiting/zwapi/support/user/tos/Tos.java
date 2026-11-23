package com.zerowaiting.zwapi.support.user.tos;

import com.zerowaiting.zwapi.member.user.shared.domain.User;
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
public class Tos {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "tos_id")
    private Long id;

    @Column(name = "tos_number", nullable = false)
    private Integer number;

    @Column(name = "tos_title", nullable = false)
    private String title;

    @Column(name = "tos_text", nullable = false)
    private String text;

    @CreatedDate
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(nullable = false)
    private LocalDateTime updatedAt;
}
