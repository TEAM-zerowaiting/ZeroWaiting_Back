package com.zerowaiting.zwapi.global.security.dto;


import com.zerowaiting.zwapi.global.enums.RoleType;
import lombok.*;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CustomUserInfoDto {
    private Long id;
    private String email;
    private RoleType role;
}
