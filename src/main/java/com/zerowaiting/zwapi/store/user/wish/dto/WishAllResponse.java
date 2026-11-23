package com.zerowaiting.zwapi.store.user.wish.dto;

import com.zerowaiting.zwapi.global.enums.StoreCategoryEnum;
import lombok.*;

import java.util.List;


@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class WishAllResponse {
    private Long wishId;  //찜 항목 id
    private Long storeId;
    private String storeName;    //가게 이름
    private String discountEvent;
    private String imgPath;
    private List<String> amenities;
}
