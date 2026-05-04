package com.zerowaiting.zwapi.member.user.auth.applications;

import com.zerowaiting.zwapi.global.enums.RoleType;
import com.zerowaiting.zwapi.global.exception.DuplicateException;
import com.zerowaiting.zwapi.global.exception.NotFoundException;
import com.zerowaiting.zwapi.global.security.JwtUtil;
import com.zerowaiting.zwapi.global.security.dto.CustomUserInfoDto;
import com.zerowaiting.zwapi.global.security.dto.TokenData;
import com.zerowaiting.zwapi.member.shared.dto.sign.SignInRequest;
import com.zerowaiting.zwapi.member.shared.dto.sign.SignInResponse;
import com.zerowaiting.zwapi.member.user.auth.domain.UserPassword;
import com.zerowaiting.zwapi.member.user.auth.domain.UserToken;
import com.zerowaiting.zwapi.member.user.auth.dto.SignUpRequest;
import com.zerowaiting.zwapi.member.user.auth.infrasturcture.AuthUserPWRepository;
import com.zerowaiting.zwapi.member.user.auth.infrasturcture.AuthUserTokenRepository;
import com.zerowaiting.zwapi.member.user.shared.domain.User;
import com.zerowaiting.zwapi.member.user.shared.infrasturctures.UserRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

import static com.zerowaiting.zwapi.member.user.shared.PlausibleNameGenerator.GENERATE_LENGTH;
import static com.zerowaiting.zwapi.member.user.shared.PlausibleNameGenerator.generate;

@Service
@RequiredArgsConstructor
public class AuthUserService {
    private final UserRepository userRepository;
    private final AuthUserPWRepository userPWRepository;
    private final PasswordEncoder passwordEncoder;
    private final ModelMapper modelMapper;
    private final AuthUserTokenRepository userTokenRepository;
    private final JwtUtil jwtUtil;
    private static final String LOCAL_PROVIDER = "LOCAL";

    public void userSignUp(SignUpRequest request) {
        String encodedPassword;

        if (userRepository.existsUserByEmail(request.getEmail()))
            throw new DuplicateException("이미 가입된 메일입니다.");

        if (userRepository.existsUserByPhoneNumber(request.getPhoneNumber()))
            throw new DuplicateException("이미 가입된 휴대폰 번호입니다.");

        do {
            encodedPassword = passwordEncoder.encode(request.getPassword());
        } while (!checkDupPassword(encodedPassword));

        User newUser = User.builder()
                .nickname(generate(GENERATE_LENGTH))
                .email(request.getEmail())
                .phoneNumber(request.getPhoneNumber())
                .build();

        User savedUser = userRepository.save(newUser);

        UserToken userToken = UserToken.builder()
                .providerId(newUser.getId().toString())
                .provider(LOCAL_PROVIDER)
                .build();

        userTokenRepository.save(userToken);

        UserPassword userPassword = UserPassword.builder()
                .user(savedUser)
                .passwordHashed(encodedPassword)
                .build();

        userPWRepository.save(userPassword);
    }

    private boolean checkDupPassword(String encodedPassword) {
        List<String> managerPasswordList = userPWRepository.findPasswordHashedAll();
        return managerPasswordList.stream().noneMatch(pw -> pw.equals(encodedPassword));
    }

    @Transactional
    public SignInResponse getUserToken(SignInRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new NotFoundException("이메일이 일치하지 않습니다."));

        String requestPassword = request.getPassword();

        CustomUserInfoDto info;

        String passwordHash = userPWRepository.findByUserId(user.getId())
                .orElseThrow().getPasswordHashed();
        if (!passwordEncoder.matches(requestPassword, passwordHash))
            throw new NotFoundException("비밀번호가 일치하지 않습니다.");

        Optional<UserToken> userToken = userTokenRepository.findByUser(user);

        info = modelMapper.map(user, CustomUserInfoDto.class);
        TokenData accessTokenData = jwtUtil.createAccessToken(info);
        TokenData refreshTokenData = jwtUtil.createRefreshToken(info);

        if (userToken.isEmpty()) {
            UserToken newUserToken = UserToken.builder()
                    .user(user)
                    .refreshToken(refreshTokenData.token())
                    .provider(LOCAL_PROVIDER)
                    .providerId(user.getId().toString())
                    .build();

            userTokenRepository.save(newUserToken);
        } else {
            userToken.get().setRefreshToken(refreshTokenData.token());
            userToken.get().setProvider(LOCAL_PROVIDER);
            userToken.get().setProviderId(user.getId().toString());
        }

        return SignInResponse.builder()
                .role(RoleType.ROLE_USER)
                .accessToken(accessTokenData.token())
                .accessExpiration(accessTokenData.expiredAt())
                .refreshToken(refreshTokenData.token())
                .refreshExpiration(refreshTokenData.expiredAt())
                .build();
    }
}
