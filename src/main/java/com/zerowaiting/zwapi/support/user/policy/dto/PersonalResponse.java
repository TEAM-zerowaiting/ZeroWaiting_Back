package com.zerowaiting.zwapi.support.user.policy.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

@Getter
@AllArgsConstructor
public class PersonalResponse {
    private List<PersonalPolicy> privacyPolicy;
    private String subPrivacyPolicy;
}
