package com.zerowaiting.zwapi.member.admin.dto;

import com.zerowaiting.zwapi.member.manager.dto.BusinessDeclarationDto;
import lombok.*;
import lombok.experimental.SuperBuilder;

@EqualsAndHashCode(callSuper = true)
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
public class BusinessDeclarationWithImg extends BusinessDeclarationDto {
    private String imgPath;
}
