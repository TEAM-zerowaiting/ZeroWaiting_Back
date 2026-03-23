package com.zerowaiting.zwapi.store.manager.menuMgmt.dto;

import com.zerowaiting.zwapi.store.shared.menu.dto.Menu;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MenuAdderRequest {
    private String dishCategory;
    private String classification;
    private String name;
    private Integer price;
    private String imgName;
    private String imgPath;
    private boolean signatureDish;
    private boolean recommendedDish;
    private boolean timeAttack;
    private Integer discountPercent;
    private Integer timeLimit;

    public Menu toEntity(Long storeId) {
        return Menu.builder()
                .storeId(storeId)
                .dishCategory(this.dishCategory)
                .classification(this.classification)
                .name(this.name)
                .price(this.price)
                .imgName(this.imgName)
                .imgPath(this.imgPath)
                .signatureDish(this.signatureDish)
                .recommendedDish(this.recommendedDish)
                .timeAttack(this.timeAttack)
                .discountPercent(this.discountPercent)
                .timeLimit(this.timeLimit)
                .build();
    }
}
