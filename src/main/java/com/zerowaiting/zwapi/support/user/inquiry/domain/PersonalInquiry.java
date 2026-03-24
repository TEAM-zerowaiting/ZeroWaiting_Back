package com.zerowaiting.zwapi.support.user.inquiry.domain;

import com.zerowaiting.zwapi.member.user.shared.domain.User;
import com.zerowaiting.zwapi.reservation.shared.domain.Reservation;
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
public class PersonalInquiry {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "personal_inquiry_id")
    private Long id;

    @OneToOne
    @OnDelete(action = OnDeleteAction.NO_ACTION)
    @JoinColumn(name = "user_id")
    private User user;

    @Column(name = "personal_inquiry_title", nullable = false)
    private String title;

    @Column(name = "personal_inquiry_text", nullable = false)
    private String text;

    @Column(name = "personal_inquiry_img_name")
    private String imgName;

    @Column(name = "personal_inquiry_img_path")
    private String imgPath;

    @CreatedDate
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(nullable = false)
    private LocalDateTime updatedAt;
}
