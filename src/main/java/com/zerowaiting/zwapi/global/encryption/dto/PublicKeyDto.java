package com.zerowaiting.zwapi.global.encryption.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class PublicKeyDto {
    private String publicKeyBase64;
}
