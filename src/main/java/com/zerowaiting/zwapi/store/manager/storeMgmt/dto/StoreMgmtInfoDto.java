package com.zerowaiting.zwapi.store.manager.storeMgmt.dto;

import com.zerowaiting.zwapi.global.enums.StoreCategoryEnum;
import com.zerowaiting.zwapi.store.manager.storeMgmt.domain.StoreSubCategory;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class StoreMgmtInfoDto {
    @NotNull(message = "잘못된 입력입니다.")
    private Long id;

    @NotBlank(message = "가게명 입력은 필수입니다.")
    private String name;

    @NotBlank(message = "가게 주소 입력은 필수입니다.")
    private String address;

    private String addressDetail;
    private String intro;
    private String explanation;

    @Pattern(regexp = "^(\\d{3}-\\d{4}-\\d{4})?$",
            message = "전화번호 형식이 올바르지 않습니다.")
    private String phoneNumber;

    private StoreCategoryEnum mainCategory;
    private List<StoreSubCategoryDto> subCategoryList;

    private String note;
    private String closeDate;

    @NotNull(message = "가게 활성화 여부 선택은 필수입니다.")
    private Boolean isActive;
}
