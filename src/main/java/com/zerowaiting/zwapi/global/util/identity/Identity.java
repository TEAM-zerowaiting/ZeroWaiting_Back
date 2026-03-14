package com.zerowaiting.zwapi.global.util.identity;

import com.zerowaiting.zwapi.global.enums.RoleType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Builder
@AllArgsConstructor
@Getter
public class Identity {
    private Long id;
    private RoleType role;
}
