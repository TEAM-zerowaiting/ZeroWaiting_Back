package com.zerowaiting.zwapi.store.shared.menu.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.zerowaiting.zwapi.store.manager.storeMgmt.domain.Store;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import java.time.LocalDateTime;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class MenuDto {
    //@JsonProperty("menuId") // 💡 JSON으로 나갈 때만 'menuId'로 이름표를 바꿔치기!
    private Long id;
    private String imgName;
    private String imgPath;
    private String dishCategory;
    private String classification;
    private String name;
    private Integer price;
    private boolean signatureDish;
    private boolean recommendedDish;
    private boolean timeAttack;
    private Integer discountPercent;
    private Integer timeLimit;
}

