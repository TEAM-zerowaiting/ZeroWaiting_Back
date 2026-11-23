package com.zerowaiting.zwapi.support.user.policy.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PersonalPolicyDto {
    private Long privacyPolicyId;
    private String title;
    private String text;
    private LocalDate date;
}
