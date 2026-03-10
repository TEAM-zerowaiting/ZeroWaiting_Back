package com.zerowaiting.zwapi.member.shared.interfaces;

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
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/members")
@RequiredArgsConstructor
public class AuthVerificationController {
    private final AuthVerificationService authVerificationService;

    @PostMapping("/")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void signWithdrawal(
            @RequestBody SignWithdrawalRequest request) {
        authVerificationService.signWithdrawal(request.getPassword());
    }

    // 이메일 중복 검사
    @GetMapping("/email-exists")
    @ResponseStatus(HttpStatus.OK)
    public Response checkExistEmail(@RequestBody EmailRequest request) {
        return Response.builder()
                .exists(authVerificationService.existEmail(request.getEmail()))
                .build();
    }

    // 폰 번호 중복검사
    @GetMapping("/phone-exists")
    @ResponseStatus(HttpStatus.OK)
    public Response checkExistPhoneNumber(@RequestBody PhoneRequest request) {
        return Response.builder()
                .exists(authVerificationService.existPhoneNumber(request))
                .build();
    }

    // 회원 이메일 찾기
    @GetMapping("/email")
    @ResponseStatus(HttpStatus.OK)
    public EmailFinderResponse findEmail(@RequestBody EmailFinderRequest request) {
        String email = authVerificationService.findEmail(request);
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
