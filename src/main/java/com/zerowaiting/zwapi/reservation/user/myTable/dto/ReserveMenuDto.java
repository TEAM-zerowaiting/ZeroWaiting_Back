package com.zerowaiting.zwapi.reservation.user.myTable.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.Builder;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ReserveMenuDto {
    private Long menuId;
    private String imgName;
    private String imgPath;
    private String dishCategory;
    private String classification;
    private String name;
    private Integer price;  //메뉴 금액
    private Integer paymentPrice;   //실제 결제한 금액
    private Boolean signatureDish;
    private Boolean recommendedDish;
    private Boolean timeAttack;
    private Integer discountPercent;
    private Integer timeLimit;  //30분 내로 예약시 타임어택 할인가 적용 가능
}
