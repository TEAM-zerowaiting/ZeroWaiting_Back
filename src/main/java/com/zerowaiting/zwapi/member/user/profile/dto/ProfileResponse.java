package com.zerowaiting.zwapi.member.user.profile.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class ProfileResponse {
    //private String imgName;
    //private String imgPath;
    private String nickname;
    private String email;
    private String phoneNumber;
}
