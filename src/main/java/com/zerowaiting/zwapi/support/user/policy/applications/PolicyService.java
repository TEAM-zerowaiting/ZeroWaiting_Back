package com.zerowaiting.zwapi.support.user.policy.applications;

import com.zerowaiting.zwapi.support.user.policy.domain.LocationPolicy;
import com.zerowaiting.zwapi.support.user.policy.domain.PrivacyPolicy;
import com.zerowaiting.zwapi.support.user.policy.dto.LocationPolicyDto;
import com.zerowaiting.zwapi.support.user.policy.dto.LocationResponse;
import com.zerowaiting.zwapi.support.user.policy.dto.PersonalPolicyDto;
import com.zerowaiting.zwapi.support.user.policy.dto.PersonalResponse;
import com.zerowaiting.zwapi.support.user.policy.infrasturctures.LocationPolicyRepository;
import com.zerowaiting.zwapi.support.user.policy.infrasturctures.PolicyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

import static com.zerowaiting.zwapi.global.util.identity.CheckRole.checkUser;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PolicyService {
    private final PolicyRepository policyRepository;
    private final LocationPolicyRepository locationPolicyRepository;

    public PersonalResponse getPrivacyPolicy() {
        checkUser();

        List<PrivacyPolicy> policies = policyRepository.findAllByOrderByCreatedAtAsc();
        if (policies.isEmpty()) {
            throw new IllegalArgumentException("개인정보 처리방침 불러오기에 실패하였습니다.");
        }

        //Entity -> Dto
        List<PersonalPolicyDto> policyList = policies.stream()
                .map(policy -> PersonalPolicyDto.builder()
                        .privacyPolicyId(policy.getId())
                        .title(policy.getTitle())
                        .text(policy.getText())
                        .date(policy.getCreatedAt().toLocalDate())
                        .build())
                .collect(Collectors.toList());

        //subPrivacyPolicy 세팅 (기획에 따라 변경)
        String subPrivacyPolicy = "본 개인정보 처리 방침은 2026년 5월 4일부터 적용됩니다.";
        return new PersonalResponse(policyList, subPrivacyPolicy);
    }

    public LocationResponse getLocationPolicy() {
        checkUser();

        List<LocationPolicy> policies = locationPolicyRepository.findAllByOrderByCreatedAtAsc();
        if (policies.isEmpty()) {
            throw new IllegalArgumentException("위치정보 이용약관 불러오기에 실패하였습니다.");
        }

        //Entity -> DTO
        List<LocationPolicyDto> policyList = policies.stream()
                .map(policy-> LocationPolicyDto.builder()
                        .locationPolicyId(policy.getId())
                        .title(policy.getTitle())
                        .text(policy.getText())
                        .date(policy.getCreatedAt().toLocalDate())
                        .build())
                .collect(Collectors.toList());

        // 4. subLocationPolicy 세팅 (기획에 따라 변경)
        String subLocationPolicy = "본 위치정보 이용약관은 2026년 5월 4일부터 적용됩니다.";

        return new LocationResponse(policyList, subLocationPolicy);

    }
}
