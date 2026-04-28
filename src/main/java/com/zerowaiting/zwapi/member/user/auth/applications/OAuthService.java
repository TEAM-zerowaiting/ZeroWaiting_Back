package com.zerowaiting.zwapi.member.user.auth.applications;

import com.zerowaiting.zwapi.global.enums.RoleType;
import com.zerowaiting.zwapi.member.user.auth.dto.KakaoLoginResponse;
import com.zerowaiting.zwapi.member.user.auth.dto.KakaoTokenResponse;
import com.zerowaiting.zwapi.member.user.auth.dto.KakaoUserInfoResponse;
import com.zerowaiting.zwapi.member.user.shared.domain.User;
import com.zerowaiting.zwapi.member.user.shared.infrasturctures.UserRepository;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import java.io.IOException;
import java.util.Objects;
import java.util.Optional;

import static com.zerowaiting.zwapi.member.user.shared.PlausibleNameGenerator.GENERATE_LENGTH;
import static com.zerowaiting.zwapi.member.user.shared.PlausibleNameGenerator.generate;

@Service
@RequiredArgsConstructor
public class OAuthService {
    @Value("${kakao.rest-api-key}")
    private String clientId;
    @Value("${kakao.client-secret}")
    private String clientSecret;

    private final UserRepository userRepository;

    public KakaoLoginResponse getAuth(String code, HttpServletResponse response) throws IOException {
        // 1. 카카오 서버로 보낼 RestTemplate 객체 생성
        RestTemplate restTemplate = new RestTemplate();

        // 2. HTTP Header 설정
        HttpEntity<MultiValueMap<String, String>> kakaoTokenRequest = getMultiValueMapHttpEntity(code);

        // 5. 카카오 서버로 POST 요청 쏘기 및 응답 받기
        ResponseEntity<KakaoTokenResponse> responseEntity = restTemplate.exchange(
                "https://kauth.kakao.com/oauth/token",
                HttpMethod.POST,
                kakaoTokenRequest,
                KakaoTokenResponse.class
        );

        // 6. 응답 본문에서 토큰 정보 추출
        KakaoTokenResponse tokenResponse = responseEntity.getBody();

        if (tokenResponse != null) {
            String accessToken = tokenResponse.getAccessToken();
            String refreshToken = tokenResponse.getRefreshToken();

            KakaoUserInfoResponse userInfo = getKakaoUserInfo(accessToken, restTemplate);
            Long kakaoId = Objects.requireNonNull(userInfo).getId();
            String kakaoEmail = userInfo.getKakaoAccount().getEmail();
            String kakaoPhoneNumber = userInfo.getKakaoAccount().getPhoneNumber();

            String randNickname = generate(GENERATE_LENGTH);
            System.out.println("userInfo: " + userInfo);

            processLoginOrSignup("KAKAO", kakaoId, kakaoEmail, kakaoPhoneNumber, randNickname, refreshToken);
            // 처리가 완료되면 프론트엔드의 메인 페이지 등으로 리다이렉트
            response.sendRedirect("https://zero-test.kgt.pe.kr/home");

            return KakaoLoginResponse.builder()
                    .id(kakaoId)
                    .email(kakaoEmail)
                    .nickname(randNickname)
                    .accessToken(accessToken)
                    .refreshToken(refreshToken)
                    .build();
        } else {
            // 토큰을 받아오지 못한 경우의 에러 처리
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "카카오 로그인 실패");
            return null;
        }
    }

    private KakaoUserInfoResponse getKakaoUserInfo(String accessToken, RestTemplate restTemplate) {
        HttpHeaders infoHeaders = new HttpHeaders();
        infoHeaders.add(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken);
        infoHeaders.add(HttpHeaders.CONTENT_TYPE, "application/x-www-form-urlencoded;charset=utf-8");

        HttpEntity<MultiValueMap<String, String>> infoRequest = new HttpEntity<>(infoHeaders);
        ResponseEntity<KakaoUserInfoResponse> infoResponse = restTemplate.exchange(
                "https://kapi.kakao.com/v2/user/me",
                HttpMethod.POST,
                infoRequest,
                KakaoUserInfoResponse.class
        );

        return infoResponse.getBody();
    }

    private @NonNull HttpEntity<MultiValueMap<String, String>> getMultiValueMapHttpEntity(String code) {
        HttpHeaders headers = new HttpHeaders();
        headers.add("Content-type", "application/x-www-form-urlencoded;charset=utf-8");

        // 3. HTTP Body 설정 (받아온 인가 code 등을 폼 데이터로 구성)
        MultiValueMap<String, String> params = new LinkedMultiValueMap<>();
        params.add("grant_type", "authorization_code");
        params.add("client_id", clientId);
        // 프론트엔드와 카카오 디벨로퍼스에 등록한 그 주소
        String redirectUri = "http://localhost:8080/api/oauth/kakao/callback";
        params.add("redirect_uri", redirectUri);
        params.add("code", code);
        params.add("client_secret", clientSecret);

        // 4. Header와 Body를 합쳐서 하나의 HttpEntity 객체로 만듦
        return new HttpEntity<>(params, headers);
    }

    public void processLoginOrSignup(String provider, Long oauthId, String email, String phoneNumber, String nickname, String refreshToken) {
        // 1. DB에서 해당 카카오 ID를 가진 유저가 있는지 확인
        Optional<User> userOptional = userRepository.findByProviderAndProviderId(provider, oauthId);

        if (userOptional.isEmpty()) {
            User newUser = User.builder()
                    .nickname(nickname)
                    .email(email)
                    .phoneNumber(phoneNumber)
                    .role(RoleType.ROLE_USER)
                    .refreshToken(refreshToken)
                    .provider(provider)
                    .providerId(oauthId)
                    .build();
            userRepository.save(newUser);
        }
    }
}

// https://kauth.kakao.com/oauth/authorize?client_id=20c157e149704d50f4359eb7da095295&redirect_uri=http://localhost:8080/api/oauth/kakao/callback&response_type=code