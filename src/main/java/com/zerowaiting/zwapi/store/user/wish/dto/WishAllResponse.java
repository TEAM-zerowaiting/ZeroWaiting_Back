package com.zerowaiting.zwapi.store.user.wish.dto;

import com.zerowaiting.zwapi.global.enums.StoreCategoryEnum;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class WishAllResponse {
    private Long dibs;  //찜 항목 id
    private Long storeId;
    private String name;    //가게 이름
    private Integer distance;
    private StoreCategoryEnum category;
    private String imgName;
    private String imgPath;
}
