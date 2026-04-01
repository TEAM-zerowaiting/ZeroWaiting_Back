package com.zerowaiting.zwapi.member.shared.interfaces;

import com.zerowaiting.zwapi.global.enums.RoleType;
import com.zerowaiting.zwapi.global.util.identity.Identity;
import com.zerowaiting.zwapi.member.manager.dto.SignUpRequest;
import com.zerowaiting.zwapi.member.shared.applications.AuthVerificationService;
import com.zerowaiting.zwapi.member.shared.dto.duplication.EmailRequest;
import com.zerowaiting.zwapi.member.shared.dto.duplication.PhoneRequest;
import com.zerowaiting.zwapi.member.shared.dto.duplication.Response;
import com.zerowaiting.zwapi.member.shared.dto.email.EmailFinderRequest;
import com.zerowaiting.zwapi.member.shared.dto.email.EmailFinderResponse;
import com.zerowaiting.zwapi.member.shared.dto.password.CodeRequest;
import com.zerowaiting.zwapi.member.shared.dto.password.SetPasswordRequest;
import com.zerowaiting.zwapi.member.shared.dto.password.TokenResponse;
import com.zerowaiting.zwapi.member.shared.dto.sign.SignWithdrawalRequest;
import com.zerowaiting.zwapi.member.shared.dto.sign.TokenGetterRequest;
import com.zerowaiting.zwapi.member.shared.dto.sign.TokenGetterResponse;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import static com.zerowaiting.zwapi.global.util.identity.IdentityGetterUtil.getIdentityInfo;

@RestController
@RequestMapping("/api/members")
@RequiredArgsConstructor
public class AuthVerificationController {
    private final AuthVerificationService authVerificationService;

    @PostMapping("/access-token")
    @ResponseStatus(HttpStatus.OK)
    public TokenGetterResponse getTokens(@RequestBody TokenGetterRequest request) {
        return authVerificationService.getTokens(request.getRefreshToken());
    }

    @GetMapping("/valid/access-token")
    @ResponseStatus(HttpStatus.OK)
    public boolean checkToken() {
        return true;
    }

    @DeleteMapping("/")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void signWithdrawal(
            @RequestBody SignWithdrawalRequest request) {
        authVerificationService.signWithdrawal(request.getPassword());
    }

    // 이메일 중복 검사
    @GetMapping("/email-exists")
    @ResponseStatus(HttpStatus.OK)
    public Response checkExistEmail(@ModelAttribute EmailRequest request) {
        return Response.builder()
                .exists(authVerificationService.existEmail(request.getEmail()))
                .build();
    }

    // 폰 번호 중복검사
    @GetMapping("/phone-exists")
    @ResponseStatus(HttpStatus.OK)
    public Response checkExistPhoneNumber(
            @NotNull(message = "role 입력")
            @RequestParam RoleType role,
            @NotBlank(message = "전화번호는 필수 입력 항목입니다.")
            @Pattern(regexp = "^\\d{3}-\\d{4}-\\d{4}$",
                    message = "전화번호 형식이 올바르지 않습니다. (예: 010-1234-5678)")
            @RequestParam String phoneNumber) {
        return Response.builder()
                .exists(authVerificationService.existPhoneNumber(role, phoneNumber))
                .build();
    }

    // 회원 이메일 찾기
    @GetMapping("/email")
    @ResponseStatus(HttpStatus.OK)
    public EmailFinderResponse findEmail(
            @NotNull(message = "role 입력")
            @RequestParam RoleType role,
            @NotBlank(message = "전화번호는 필수 입력 항목입니다.")
            @Pattern(regexp = "^\\d{3}-\\d{4}-\\d{4}$",
                    message = "전화번호 형식이 올바르지 않습니다. (예: 010-1234-5678)")
            @RequestParam String phoneNumber) {
        String email = authVerificationService.findEmail(role, phoneNumber);
        return EmailFinderResponse.builder().email(email).build();
    }

    @PostMapping("/password/reset/verify")
    @ResponseStatus(HttpStatus.OK)
    public TokenResponse verifyCode(@RequestBody CodeRequest request) {
        String token = authVerificationService.verifyCode(request);
        return TokenResponse.builder().resetToken(token).build();
    }

    @PostMapping("/password/reset")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public void resetPassword(@RequestBody SetPasswordRequest request) {
        authVerificationService.resetPassword(request);
    }
}
