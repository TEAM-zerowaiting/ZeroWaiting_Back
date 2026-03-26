package com.zerowaiting.zwapi.reservation.manager.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MenuDto {
    private Long reserveMenuId;
    private String imgName;
    private String imgPath;
    private String name;
    private Integer price;
    private String timeAttack;
    private Integer discountPercent;
    private Integer timeLimit;
}
