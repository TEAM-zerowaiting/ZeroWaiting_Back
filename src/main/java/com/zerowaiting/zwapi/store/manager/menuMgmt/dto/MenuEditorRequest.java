package com.zerowaiting.zwapi.store.manager.menuMgmt.dto;

import com.zerowaiting.zwapi.store.shared.menu.dto.MenuDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public class MenuEditorRequest {
    private Long menuId;                // 메뉴 식별자
    private String dishCategory;    // 메뉴 카테고리
    private String classification;  // 구분 (식사류, 안주류 등)
    private String name;            // 메뉴 이름
    private Integer price;          // 메뉴 가격
    private boolean signatureDish;  // 대표 메뉴 여부
    private boolean recommendedDish;// 추천 메뉴 여부
    private boolean timeAttack;     // 타임어택 여부
    private Integer discountPercent;// 할인율
    private Integer timeLimit;      // 타임어택 제한 시간
}

