package com.zerowaiting.zwapi.member.user.auth.applications;

import com.zerowaiting.zwapi.global.enums.RoleType;
import com.zerowaiting.zwapi.global.security.JwtUtil;
import com.zerowaiting.zwapi.global.security.dto.CustomUserInfoDto;
import com.zerowaiting.zwapi.global.security.dto.TokenData;
import com.zerowaiting.zwapi.member.user.auth.domain.UserToken;
import com.zerowaiting.zwapi.member.user.auth.dto.*;
import com.zerowaiting.zwapi.member.user.auth.infrasturcture.AuthUserTokenRepository;
import com.zerowaiting.zwapi.member.user.shared.domain.User;
import com.zerowaiting.zwapi.member.user.shared.infrasturctures.UserRepository;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.client.RestTemplate;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Objects;
import java.util.Optional;

import static com.zerowaiting.zwapi.member.user.shared.PlausibleNameGenerator.GENERATE_LENGTH;
import static com.zerowaiting.zwapi.member.user.shared.PlausibleNameGenerator.generate;

@Service
@RequiredArgsConstructor
public class OAuthService {
    private static final String KAKAO_PROVIDER = "KAKAO";
    private static final String NAVER_PROVIDER = "NAVER";

    @Value("${kakao.rest-api-key}")
    private String kakaoClientId;
    @Value("${kakao.client-secret}")
    private String kakaoClientSecret;
    @Value("${kakao.authorization-grant-type}")
    private String kakaoAuthorizationGrantType;
    @Value("${kakao.redirect-uri}")
    private String kakaoRedirectUri;
    @Value("${kakao.authorization-uri}")
    private String kakaoAuthorizationUri;
    @Value("${kakao.token-uri}")
    private String kakaoTokenUri;
    @Value("${kakao.user-info-uri}")
    private String kakaoUserInfoUri;

    @Value("${naver.rest-api-key}")
    private String naverClientId;
    @Value("${naver.client-secret}")
    private String naverClientSecret;
    @Value("${naver.authorization-grant-type}")
    private String naverAuthorizationGrantType;
    @Value("${naver.redirect-uri}")
    private String naverRedirectUri;
    @Value("${naver.authorization-uri}")
    private String naverAuthorizationUri;
    @Value("${naver.token-uri}")
    private String naverTokenUri;
    @Value("${naver.user-info-uri}")
    private String naverUserInfoUri;

    private final UserRepository userRepository;
    private final AuthUserTokenRepository userTokenRepository;
    private final JwtUtil jwtUtil;
    private final ModelMapper modelMapper;

    public KakaoLoginResponse getKakaoAuth(String code, HttpServletResponse response) throws IOException {
        // 1. 카카오 서버로 보낼 RestTemplate 객체 생성
        RestTemplate restTemplate = new RestTemplate();

        // 2. HTTP Header 설정
        HttpEntity<MultiValueMap<String, String>> kakaoTokenRequest = getMultiValueMapHttpEntity(code, KAKAO_PROVIDER);

        ResponseEntity<KakaoTokenResponse> responseEntity = restTemplate.exchange(
                kakaoTokenUri,
                HttpMethod.POST,
                kakaoTokenRequest,
                KakaoTokenResponse.class
        );

        KakaoTokenResponse tokenResponse = responseEntity.getBody();

        if (tokenResponse != null) {
            String accessToken = tokenResponse.getAccessToken();
            String refreshToken = tokenResponse.getRefreshToken();

            KakaoUserInfoResponse userInfo = getKakaoUserInfo(accessToken, restTemplate);
            String kakaoEmail = userInfo.getKakaoAccount().getEmail();
            String kakaoPhoneNumber = userInfo.getKakaoAccount().getPhoneNumber();

            String randNickname = generate(GENERATE_LENGTH);

            // 사실 이부분은 웹이라 manager에 적용해야 하는 부분임.
            User user = processLoginOrSignup(kakaoEmail, kakaoPhoneNumber, randNickname);

            return KakaoLoginResponse.builder()
                    .id(user.getId())
                    .provider(KAKAO_PROVIDER)
                    .accessToken(accessToken)
                    .refreshToken(refreshToken)
                    .build();
        } else {
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "카카오 로그인 실패");
            return null;
        }
    }

    public KakaoLoginResponse getKakaoInfo(KakaoOAuthRequest request) {
        RestTemplate restTemplate = new RestTemplate();

        KakaoUserInfoResponse userInfo = getKakaoUserInfo(request.getAccessToken(), restTemplate);
        String kakaoEmail = userInfo.getKakaoAccount().getEmail();
        String kakaoPhoneNumber = userInfo.getKakaoAccount().getPhoneNumber();
        String randNickname = generate(GENERATE_LENGTH);

        User user = processLoginOrSignup(kakaoEmail, kakaoPhoneNumber, randNickname);
        CustomUserInfoDto info = modelMapper.map(user, CustomUserInfoDto.class);
        TokenData access = jwtUtil.createAccessToken(info);
        TokenData refresh = jwtUtil.createRefreshToken(info);

        System.out.println(access.token() + access.expiredAt() + refresh.token() + refresh.expiredAt());
        return KakaoLoginResponse.builder()
                .id(user.getId())
                .provider(KAKAO_PROVIDER)
                .accessToken(access.token())
                .accessExpiration(access.expiredAt())
                .refreshToken(refresh.token())
                .refreshExpiration(refresh.expiredAt())
                .build();
    }

    private KakaoUserInfoResponse getKakaoUserInfo(String accessToken, RestTemplate restTemplate) {
        HttpHeaders infoHeaders = new HttpHeaders();
        infoHeaders.add(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken);
        infoHeaders.add(HttpHeaders.CONTENT_TYPE, "application/x-www-form-urlencoded;charset=utf-8");

        HttpEntity<MultiValueMap<String, String>> infoRequest = new HttpEntity<>(infoHeaders);
        ResponseEntity<KakaoUserInfoResponse> infoResponse = restTemplate.exchange(
                kakaoUserInfoUri,
                HttpMethod.POST,
                infoRequest,
                KakaoUserInfoResponse.class
        );

        return infoResponse.getBody();
    }

    private @NonNull HttpEntity<MultiValueMap<String, String>> getMultiValueMapHttpEntity(String code, String provider) {
        HttpHeaders headers = new HttpHeaders();
        headers.add(HttpHeaders.CONTENT_TYPE, "application/x-www-form-urlencoded;charset=utf-8");

        MultiValueMap<String, String> params = new LinkedMultiValueMap<>();
        switch (provider) {
            case KAKAO_PROVIDER: {
                params.add("grant_type", kakaoAuthorizationGrantType);
                params.add("client_id", kakaoClientId);
                params.add("redirect_uri", kakaoRedirectUri);
                params.add("code", code);
                params.add("client_secret", kakaoClientSecret);
                break;
            }
            case NAVER_PROVIDER: {
                params.add("grant_type", naverAuthorizationGrantType);
                params.add("client_id", naverClientId);
                params.add("redirect_uri", naverRedirectUri);
                params.add("code", code);
                params.add("client_secret", naverClientSecret);
                break;
            }
        }

        return new HttpEntity<>(params, headers);
    }

    public NaverLoginResponse getNaverAuth(@RequestParam("code") String code, HttpServletResponse response) throws IOException {
        RestTemplate restTemplate = new RestTemplate();

        // 2. HTTP Header 설정
        HttpEntity<MultiValueMap<String, String>> naverTokenRequest = getMultiValueMapHttpEntity(code, NAVER_PROVIDER);
        ResponseEntity<NaverTokenResponse> responseEntity = restTemplate.exchange(
                naverTokenUri,
                HttpMethod.POST,
                naverTokenRequest,
                NaverTokenResponse.class
        );

        NaverTokenResponse tokenResponse = responseEntity.getBody();

        if (tokenResponse != null) {
            String accessTokenForNaver = tokenResponse.getAccessToken();

            NaverUserInfoResponse userInfo = getNaverUserInfo(accessTokenForNaver, restTemplate);

            String naverEmail = userInfo.getNaverResponse().getEmail();
            String naverPhoneNumber = userInfo.getNaverResponse().getMobile();
            String randNickname = generate(GENERATE_LENGTH);

            User user = processLoginOrSignup(naverEmail, naverPhoneNumber, randNickname);
            CustomUserInfoDto info = modelMapper.map(user, CustomUserInfoDto.class);
            TokenData access = jwtUtil.createAccessToken(info);
            TokenData refresh = jwtUtil.createRefreshToken(info);

            return NaverLoginResponse.builder()
                    .id(user.getId())
                    .provider(NAVER_PROVIDER)
                    .accessToken(access.token())
                    .accessExpiration(access.expiredAt())
                    .refreshToken(refresh.token())
                    .refreshExpiration(refresh.expiredAt())
                    .build();
        } else {
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "네이버 로그인 실패");
            return null;
        }
    }

    public NaverLoginResponse getNaverInfo(@RequestBody NaverOAuthRequest request) {
        RestTemplate restTemplate = new RestTemplate();

        NaverUserInfoResponse userInfo = getNaverUserInfo(request.getAccessToken(), restTemplate);

        String naverEmail = userInfo.getNaverResponse().getEmail();
        String naverPhoneNumber = userInfo.getNaverResponse().getMobile();
        String randNickname = generate(GENERATE_LENGTH);

        User user = processLoginOrSignup(naverEmail, naverPhoneNumber, randNickname);
        CustomUserInfoDto info = modelMapper.map(user, CustomUserInfoDto.class);
        TokenData access = jwtUtil.createAccessToken(info);
        TokenData refresh = jwtUtil.createRefreshToken(info);

        return NaverLoginResponse.builder()
                .id(user.getId())
                .provider(NAVER_PROVIDER)
                .accessToken(access.token())
                .accessExpiration(access.expiredAt())
                .refreshToken(refresh.token())
                .refreshExpiration(refresh.expiredAt())
                .build();
    }

    private NaverUserInfoResponse getNaverUserInfo(String accessToken, RestTemplate restTemplate) {
        HttpHeaders infoHeaders = new HttpHeaders();
        infoHeaders.add(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken);
        infoHeaders.add(HttpHeaders.CONTENT_TYPE, "application/x-www-form-urlencoded;charset=utf-8");

        HttpEntity<MultiValueMap<String, String>> infoRequest = new HttpEntity<>(infoHeaders);
        ResponseEntity<NaverUserInfoResponse> infoResponse = restTemplate.exchange(
                naverUserInfoUri,
                HttpMethod.GET,
                infoRequest,
                NaverUserInfoResponse.class
        );

        return infoResponse.getBody();
    }

    @Transactional
    public User processLoginOrSignup(String email, String phoneNumber, String nickname) {
        // 이거 쓰레드 3개로 나눠서 비동기 처리 해도 괜찮을 듯. 나중에 DB가 커지면 체감 심할 것.
        Optional<User> phoneUser = userRepository.findByPhoneNumber(phoneNumber);

        if (phoneUser.isEmpty()) { // 이거는 진짜 회원가입
            User newUser = User.builder()
                    .nickname(nickname)
                    .email(email)
                    .phoneNumber(phoneNumber)
                    .role(RoleType.ROLE_USER)
                    .build();
            return userRepository.save(newUser);
        } else { // 어떤 경로가 되었든 회원가입을 진행했다는 증거
            User existUser = phoneUser.get();

            existUser.setNickname(nickname);
            existUser.setEmail(email);

            return userRepository.save(existUser);
        }
    }
}