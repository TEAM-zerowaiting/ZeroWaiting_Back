package com.zerowaiting.zwapi.member.shared.applications;

import com.zerowaiting.zwapi.global.enums.RoleType;
import com.zerowaiting.zwapi.global.exception.BadRequestException;
import com.zerowaiting.zwapi.global.exception.NotFoundException;
import com.zerowaiting.zwapi.global.exception.NotMatchedException;
import com.zerowaiting.zwapi.global.exception.UnauthorizedException;
import com.zerowaiting.zwapi.global.redis.RedisService;
import com.zerowaiting.zwapi.global.security.JwtUtil;
import com.zerowaiting.zwapi.global.security.dto.CustomUserInfoDto;
import com.zerowaiting.zwapi.global.security.dto.TokenData;
import com.zerowaiting.zwapi.global.util.identity.Identity;
import com.zerowaiting.zwapi.member.admin.Admin;
import com.zerowaiting.zwapi.member.admin.AdminRepository;
import com.zerowaiting.zwapi.member.manager.domain.Manager;
import com.zerowaiting.zwapi.member.manager.domain.ManagerPassword;
import com.zerowaiting.zwapi.member.manager.infrastructures.AuthManagerPWRepository;
import com.zerowaiting.zwapi.member.manager.infrastructures.AuthManagerRepository;
import com.zerowaiting.zwapi.member.shared.dto.password.CodeRequest;
import com.zerowaiting.zwapi.member.shared.dto.password.SetPasswordRequest;
import com.zerowaiting.zwapi.member.shared.dto.sign.TokenGetterResponse;
import com.zerowaiting.zwapi.member.user.auth.domain.UserPassword;
import com.zerowaiting.zwapi.member.user.auth.domain.UserToken;
import com.zerowaiting.zwapi.member.user.auth.infrasturcture.AuthUserPWRepository;
import com.zerowaiting.zwapi.member.user.auth.infrasturcture.AuthUserTokenRepository;
import com.zerowaiting.zwapi.member.user.shared.domain.User;
import com.zerowaiting.zwapi.member.user.shared.infrasturctures.UserRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.function.BiConsumer;
import java.util.function.Function;

import static com.zerowaiting.zwapi.global.enums.RoleType.ROLE_USER;
import static com.zerowaiting.zwapi.global.util.identity.IdentityGetterUtil.getIdentityInfo;

@Service
@RequiredArgsConstructor
public class AuthVerificationService {
    private final AuthManagerRepository authManagerRepository;
    private final AuthManagerPWRepository authManagerPWRepository;
    private final UserRepository userRepository;
    private final AuthUserPWRepository authUserPWRepository;
    private final AuthUserTokenRepository userTokenRepository;
    private final AdminRepository adminRepository;
    private final PasswordEncoder passwordEncoder;
    private final RedisService redisService;
    private final ModelMapper modelMapper;
    private final JwtUtil jwtUtil;

    @Value("${spring.data.redis.timeout}")
    private Long REDIS_TIMEOUT;

    @Transactional
    public TokenGetterResponse getTokens(String refreshToken) {
        Identity identity = getIdentityInfo();

        return switch (identity.getRole()) {
            case ROLE_ADMIN -> {
                Admin admin = adminRepository.findById(identity.getId())
                        .orElseThrow(() -> new NotFoundException("사용자가 없습니다."));
                yield processTokenRefresh(admin, Admin::getRefreshToken, Admin::setRefreshToken, refreshToken);
            }
            case ROLE_MANAGER -> {
                Manager manager = authManagerRepository.findById(identity.getId())
                        .orElseThrow(() -> new NotFoundException("사용자가 없습니다."));
                yield processTokenRefresh(manager, Manager::getRefreshToken, Manager::setRefreshToken, refreshToken);
            }
            case ROLE_USER -> {
                User user = userRepository.findById(identity.getId())
                        .orElseThrow(() -> new NotFoundException("사용자가 없습니다."));
                UserToken userToken = userTokenRepository.findByUser(user)
                        .orElseThrow(() -> new NotFoundException("다시 로그인 해주세요."));
                yield processTokenRefresh(userToken, UserToken::getRefreshToken, UserToken::setRefreshToken, refreshToken);
            }
            default -> throw new UnauthorizedException("알 수 없는 권한입니다.");
        };
    }

    private <T> TokenGetterResponse processTokenRefresh(
            T entity,
            Function<T, String> tokenGetter,
            BiConsumer<T, String> tokenSetter,
            String clientRefreshToken) {

        String savedRefreshToken = tokenGetter.apply(entity);

        if (!clientRefreshToken.equals(savedRefreshToken)) {
            throw new UnauthorizedException("토큰 정보가 일치하지 않습니다. 다시 로그인해주세요.");
        }

        CustomUserInfoDto info = modelMapper.map(entity, CustomUserInfoDto.class);
        TokenData newAccessTokenData = jwtUtil.createAccessToken(info);
        TokenData newRefreshToken = jwtUtil.createRefreshToken(info);

        tokenSetter.accept(entity, newRefreshToken.token());

        return TokenGetterResponse.builder()
                .accessToken(newAccessTokenData.token())
                .accessExpiredAt(newAccessTokenData.expiredAt())
                .refreshToken(newRefreshToken.token())
                .refreshExpiredAt(newRefreshToken.expiredAt())
                .build();
    }


    @Transactional
    public void signWithdrawal(String password) {
        Identity identity = getIdentityInfo();
        long id = identity.getId();

        if (identity.getRole().equals(RoleType.ROLE_MANAGER)) {
            authManagerRepository.findById(id).orElseThrow(
                    () -> new NotFoundException("계정이 존재하지 않습니다."));
            ManagerPassword managerPassword =
                    authManagerPWRepository.findByManagerId(id)
                            .orElseThrow(() -> new NotFoundException("계정이 존재하지 않습니다."));
            if (passwordEncoder.matches(password, managerPassword.getPasswordHashed())) {
                System.out.println("회원탈퇴 되나?");
                authManagerRepository.deleteById(id);
            }

        } else if (identity.getRole().equals(ROLE_USER)) {
            userRepository.findById(id).orElseThrow(
                    () -> new NotFoundException("계정이 존재하지 않습니다."));
            UserPassword userPassword =
                    authUserPWRepository.findByUserId(id)
                            .orElseThrow(() -> new NotFoundException("계정이 존재하지 않습니다."));
            if (passwordEncoder.matches(password, userPassword.getPasswordHashed())) {
                userRepository.deleteById(id);
            }
        }
    }

    @Transactional
    public boolean existEmail(String email) {
        return authManagerRepository.existsManagerByEmail(email)
                || userRepository.existsUserByEmail(email);
    }

    @Transactional
    public boolean existPhoneNumber(RoleType role, String phoneNumber) {
	System.out.println("찍혀야 하는데..." + role + phoneNumber);
     	 return switch (role) {
            case ROLE_ADMIN -> adminRepository.existsAdminByPhoneNumber(phoneNumber);
            case ROLE_MANAGER -> authManagerRepository.existsManagerByPhoneNumber(phoneNumber);
            case ROLE_USER -> userRepository.existsUserByPhoneNumber(phoneNumber);
        };
    }

    @Transactional
    public String findEmail(RoleType role, String phoneNumber) {
        String email = "";
        switch (role) {
            case ROLE_MANAGER: {
                email = authManagerRepository.findEmailByPhoneNumber(phoneNumber)
                        .orElseThrow(() -> new BadRequestException("해당 번호로 가입된 이메일이 없습니다."));
                break;
            }
            case ROLE_USER: {
                email = userRepository.findEmailByPhoneNumber(phoneNumber)
                        .orElseThrow(() -> new BadRequestException("해당 번호로 가입된 이메일이 없습니다."));
                break;
            }
        };
        return email;
    }

    /**
     * 이메일 인증 코드 확인
     * @param request : email (계정 생성 시 넣었던 이메일), code (이메일로 전송되었던 코드)
     * @return : token
     */
    public String verifyCode(CodeRequest request) {
        if (request.getCode().equals(redisService.getValues(request.getEmail()))) {

            CustomUserInfoDto info = modelMapper.map(request, CustomUserInfoDto.class);
            TokenData tokenData = jwtUtil.createAccessToken(info);
            redisService.setValues(tokenData.token(), request.getEmail(), REDIS_TIMEOUT);

            return tokenData.token();
        } else {
            throw new NotMatchedException("인증코드가 일치하지 않습니다.");
        }
    }

    @Transactional
    public void resetPassword(SetPasswordRequest request) {
        String email = redisService.getValues(request.getResetToken());
        String encodedPassword = passwordEncoder.encode(request.getNewPassword());
        Optional<Manager> manager = authManagerRepository.findByEmail(email);
        Optional<User> user = userRepository.findByEmail(email);

        if (manager.isEmpty() && user.isEmpty())
            throw new NotFoundException("계정이 존재하지 않습니다.");

        if (manager.isPresent()) {
            ManagerPassword managerPassword = authManagerPWRepository.findByManagerId(manager.get().getId())
                    .orElseThrow(() -> new NotFoundException("비밀번호 정보가 존재하지 않습니다."));
            managerPassword.setPasswordHashed(encodedPassword);
        } else {
            UserPassword userPassword = authUserPWRepository.findByUserId(user.get().getId())
                    .orElseThrow(() -> new NotFoundException("비밀번호 정보가 존재하지 않습니다."));

            userPassword.setPasswordHashed(encodedPassword);
        }

        redisService.deleteValues(request.getResetToken());
    }
}
