package com.zerowaiting.zwapi.member.user.auth.interfaces;

import com.zerowaiting.zwapi.global.exception.IOException;
import com.zerowaiting.zwapi.member.user.auth.applications.OAuthService;
import com.zerowaiting.zwapi.member.user.auth.dto.KakaoLoginResponse;
import com.zerowaiting.zwapi.member.user.auth.dto.KakaoTokenResponse;
import com.zerowaiting.zwapi.member.user.auth.dto.KakaoUserInfoResponse;
import com.zerowaiting.zwapi.member.user.auth.dto.NaverLoginResponse;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;

import java.util.Objects;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/oauth")
public class OAuthController {

    private final OAuthService oauthService;

    @GetMapping("/kakao/callback")
    public KakaoLoginResponse kakaoCallback(@RequestParam("code") String code, HttpServletResponse response) throws IOException, java.io.IOException {
        return oauthService.getKakaoAuth(code, response);
    }

    @GetMapping("/naver/callback")
    public NaverLoginResponse naverCallback(@RequestParam("code") String code, HttpServletResponse response) throws IOException, java.io.IOException {
        return oauthService.getNaverAuth(code, response);
    }

}
