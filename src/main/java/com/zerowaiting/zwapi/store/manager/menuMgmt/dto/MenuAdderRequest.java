package com.zerowaiting.zwapi.store.manager.menuMgmt.dto;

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
}
