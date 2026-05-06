package com.zerowaiting.zwapi.support.user.policy.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

@Getter
@AllArgsConstructor
public class LocationResponse {
    private List<LocationPolicyDto> locationPolicy;
    private String subLocationPolicy;
}
