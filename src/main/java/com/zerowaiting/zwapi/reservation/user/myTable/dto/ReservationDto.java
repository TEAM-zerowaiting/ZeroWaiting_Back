package com.zerowaiting.zwapi.reservation.user.myTable.dto;

import com.zerowaiting.zwapi.global.enums.StoreCategoryEnum;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ReservationDto {
    private String storeName;
    private StoreCategoryEnum storeCategory;
    private String date;    //ex) "10.10.(월)"
    private String time;    //ex) "오전 09:00"
    private Integer tableNumber;
    private Integer occupiedTime;
    private Integer headCount;
    private Integer totalPrice;
}
