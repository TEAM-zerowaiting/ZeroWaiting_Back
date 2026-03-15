package com.zerowaiting.zwapi.member.shared.applications;

import com.zerowaiting.zwapi.global.enums.RoleType;
import com.zerowaiting.zwapi.global.exception.BadRequestException;
import com.zerowaiting.zwapi.global.exception.NotFoundException;
import com.zerowaiting.zwapi.global.exception.NotMatchedException;
import com.zerowaiting.zwapi.global.exception.UnauthorizedException;
import com.zerowaiting.zwapi.global.security.CustomUserDetails;
import com.zerowaiting.zwapi.global.security.JwtUtil;
import com.zerowaiting.zwapi.global.security.dto.CustomUserInfoDto;
import com.zerowaiting.zwapi.global.redis.RedisService;
import com.zerowaiting.zwapi.global.util.identity.Identity;
import com.zerowaiting.zwapi.member.admin.Admin;
import com.zerowaiting.zwapi.member.admin.AdminRepository;
import com.zerowaiting.zwapi.member.manager.domain.Manager;
import com.zerowaiting.zwapi.member.manager.domain.ManagerPassword;
import com.zerowaiting.zwapi.member.manager.infrastructures.AuthManagerPWRepository;
import com.zerowaiting.zwapi.member.manager.infrastructures.AuthManagerRepository;
import com.zerowaiting.zwapi.member.shared.dto.duplication.PhoneRequest;
import com.zerowaiting.zwapi.member.shared.dto.email.EmailFinderRequest;
import com.zerowaiting.zwapi.member.shared.dto.password.CodeRequest;
import com.zerowaiting.zwapi.member.shared.dto.password.SetPasswordRequest;
import com.zerowaiting.zwapi.member.shared.dto.sign.TokenGetterResponse;
import com.zerowaiting.zwapi.member.user.auth.domain.UserPassword;
import com.zerowaiting.zwapi.member.user.auth.infrasturcture.AuthUserPWRepository;
import com.zerowaiting.zwapi.member.user.shared.domain.User;
import com.zerowaiting.zwapi.member.user.shared.infrasturctures.UserRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;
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
                yield processTokenRefresh(user, User::getRefreshToken, User::setRefreshToken, refreshToken);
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
        String newRefreshToken = jwtUtil.createRefreshToken(info);

        tokenSetter.accept(entity, newRefreshToken);

        return TokenGetterResponse.builder()
                .accessToken(jwtUtil.createAccessToken(info))
                .refreshToken(newRefreshToken)
                .build();
    }


    @Transactional
    public void signWithdrawal(String password) {

        // SecurityContextHolder가 요청 쓰레드마다 존재
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        Object principal = Objects.requireNonNull(auth).getPrincipal();

        long id = -1;
        if (principal instanceof CustomUserDetails userDetails) {
            String strId = userDetails.getUsername();
            id = Long.parseLong(strId);
        }

        String roleCode = auth.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .findFirst()
                .orElse("");

        if (roleCode.equals(RoleType.ROLE_MANAGER.getCode())) {
            authManagerRepository.findById(id).orElseThrow(
                    () -> new NotFoundException("계정이 존재하지 않습니다."));
            ManagerPassword managerPassword =
                    authManagerPWRepository.findByManagerId(id)
                            .orElseThrow(() -> new NotFoundException("계정이 존재하지 않습니다."));
            if (passwordEncoder.matches(password, managerPassword.getPasswordHashed()))
                authManagerRepository.deleteById(id);

        } else if (roleCode.equals(ROLE_USER.getCode())) {
            userRepository.findById(id).orElseThrow(
                    () -> new NotFoundException("계정이 존재하지 않습니다."));
            UserPassword userPassword =
                    authUserPWRepository.findByUserId(id)
                            .orElseThrow(() -> new NotFoundException("계정이 존재하지 않습니다."));
            if (passwordEncoder.matches(password, userPassword.getPasswordHashed()))
                userRepository.deleteById(id);
        }
    }

    @Transactional
    public boolean existEmail(String email) {
        return authManagerRepository.existsManagerByEmail(email)
                || userRepository.existsUserByEmail(email);
    }

    @Transactional
    public boolean existPhoneNumber(PhoneRequest request) {
        return switch (request.getRole()) {
            case ROLE_ADMIN -> adminRepository.existsAdminByPhoneNumber(request.getPhoneNumber());
            case ROLE_MANAGER -> authManagerRepository.existsManagerByPhoneNumber(request.getPhoneNumber());
            case ROLE_USER -> userRepository.existsUserByPhoneNumber(request.getPhoneNumber());
        };
    }

    @Transactional
    public String findEmail(EmailFinderRequest request) {
        String email = "";
        switch (request.getRole()) {
            case ROLE_MANAGER: {
                email = authManagerRepository.findEmailByPhoneNumber(request.getPhoneNumber())
                        .orElseThrow(() -> new BadRequestException("해당 번호로 가입된 이메일이 없습니다."));
                break;
            }
            case ROLE_USER: {
                email = userRepository.findEmailByPhoneNumber(request.getPhoneNumber())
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
        System.out.println();
        System.out.println();System.out.println();System.out.println();System.out.println();System.out.println();System.out.println();
        System.out.println(request.getEmail());
        System.out.println(request.getCode());
        if (request.getCode().equals(redisService.getValues(request.getEmail()))) {

            CustomUserInfoDto info = modelMapper.map(request, CustomUserInfoDto.class);
            String token = jwtUtil.createAccessToken(info);
            redisService.setValues(token, request.getEmail(), REDIS_TIMEOUT);

            return token;
        } else {
            throw new NotMatchedException("인증코드가 일치하지 않습니다.");
        }
    }

    @Transactional
    public void resetPassword(SetPasswordRequest request) {
        System.out.println(request.getNewPassword());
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
