package com.zerowaiting.zwapi.member.manager.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.time.LocalDate;

@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
public class BusinessDeclarationDto {
    private String corporationName;
    private String corporationNumber;

    @NotNull(message = "대표자명은 필수입니다.")
    private String representativeName;

    @NotNull(message = "대표자 생년월일은 필수입니다.")
    private LocalDate dateOfBirth;

    @NotNull(message = "영업소명칭은 필수입니다.")
    private String businessName;

    @NotNull(message = "우편번호 입력은 필수입니다.")
    private String zoneCode;

    @NotNull(message = "소재지은 필수입니다.")
    private String registeredAddress;

    @NotNull(message = "상세주소 입력은 필수입니다.")
    private String registeredAddressDetail;

    @NotNull(message = "영업장 면적은 필수입니다.")
    private Float businessArea;

    @NotNull(message = "영업의 종류는 필수입니다.")
    private String typeOfBusiness;

    @NotNull(message = "영업의 형태는 필수입니다.")
    private String formOfBusiness;

    @NotNull(message = "최신 신고 일자는 필수입니다.")
    private LocalDate latestDeclarationDate;

    @NotNull(message = "사업자번호 입력은 필수입니다.")
    private String businessNumber;

    @NotNull(message = "은행코드는 필수입니다.")
    private String bankCode;

    @NotNull(message = "계좌번호 입력은 필수입니다.")
    private String accountNumber;

    @NotNull(message = "예금주명은 필수입니다.")
    private String accountHolderName;
}
