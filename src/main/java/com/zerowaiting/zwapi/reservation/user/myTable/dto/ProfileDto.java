package com.zerowaiting.zwapi.reservation.user.myTable.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ProfileDto {
    private String imgName;
    private String imgPath;
    private String nickName;
}
