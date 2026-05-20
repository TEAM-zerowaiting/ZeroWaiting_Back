package com.zerowaiting.zwapi.support.user.policy.interfaces;

import com.zerowaiting.zwapi.support.user.policy.applications.PolicyService;
import com.zerowaiting.zwapi.support.user.policy.dto.LocationResponse;
import com.zerowaiting.zwapi.support.user.policy.dto.PersonalResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class PolicyController {
    private final PolicyService policyService;

    @GetMapping("/api/policy/privacy")
    @ResponseStatus(HttpStatus.OK)
    public PersonalResponse getPrivacyPolicy() {
        return policyService.getPrivacyPolicy();
    }

    @GetMapping("/api/policy/location")
    @ResponseStatus(HttpStatus.OK)
    public LocationResponse getLocationPolicy() {
        return policyService.getLocationPolicy();
    }
}
