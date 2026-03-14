package com.zerowaiting.zwapi.store.manager.menuMgmt.dto;

import com.zerowaiting.zwapi.store.manager.menuMgmt.domain.Menu;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MenuEditorRequest {
    private Long id;                // 메뉴 식별자
    private String dishCategory;    // 메뉴 카테고리
    private String classification;  // 구분 (식사류, 안주류 등)
    private String name;            // 메뉴 이름
    private Integer price;          // 메뉴 가격
    private String imgName;         // 이미지 파일명
    private String imgPath;         // 이미지 경로
    private boolean signatureDish;  // 대표 메뉴 여부
    private boolean recommendedDish;// 추천 메뉴 여부
    private boolean timeAttack;     // 타임어택 여부
    private Integer discountPercent;// 할인율
    private Integer timeLimit;      // 타임어택 제한 시간

    // Entity를 DTO로 변환 (조회 시 사용)
    public static MenuEditorRequest toDTO(Menu menu) {
        return MenuEditorRequest.builder()
                .id(menu.getId())
                .dishCategory(menu.getDishCategory())
                .classification(menu.getClassification())
                .name(menu.getName())
                .price(menu.getPrice())
                .imgName(menu.getImgName())
                .imgPath(menu.getImgPath())
                .signatureDish(menu.isSignatureDish())
                .recommendedDish(menu.isRecommendedDish())
                .timeAttack(menu.isTimeAttack())
                .discountPercent(menu.getDiscountPercent())
                .timeLimit(menu.getTimeLimit())
                .build();
    }
}

