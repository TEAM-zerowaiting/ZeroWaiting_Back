package com.zerowaiting.zwapi.global.encryption.interfaces;

import com.zerowaiting.zwapi.global.encryption.dto.PublicKeyDto;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.security.PublicKey;
import java.util.Base64;

@RestController
@RequestMapping("/api/crypt")
@RequiredArgsConstructor
public class CryptController {
    private final PublicKey publicKey;

    @GetMapping("/public-key")
    @ResponseStatus(HttpStatus.OK)
    public PublicKeyDto getPublicKey() {
        return PublicKeyDto.builder()
                .publicKeyBase64(Base64.getEncoder().encodeToString(publicKey.getEncoded()))
                .build();
    }
}
