package com.zerowaiting.zwapi.support.user.policy.applications;

import com.zerowaiting.zwapi.support.user.policy.domain.PrivacyPolicy;
import com.zerowaiting.zwapi.support.user.policy.dto.PersonalPolicy;
import com.zerowaiting.zwapi.support.user.policy.dto.PersonalResponse;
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

    public PersonalResponse getPrivacyPolicy() {
        checkUser();

        List<PrivacyPolicy> policies = policyRepository.findAllByOrderByCreatedAtAsc();

        //Entity -> Dto
        List<PersonalPolicy> policyList = policies.stream()
                .map(policy ->PersonalPolicy.builder()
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
}
