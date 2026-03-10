package com.zerowaiting.zwapi.member.user.auth.interfaces;

import com.zerowaiting.zwapi.member.shared.dto.sign.SignInRequest;
import com.zerowaiting.zwapi.member.shared.dto.sign.SignInResponse;
import com.zerowaiting.zwapi.member.user.auth.applications.AuthUserService;
import com.zerowaiting.zwapi.member.user.auth.dto.SignUpRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/members")
@RequiredArgsConstructor
public class AuthUserController {
    private final AuthUserService authUserService;

    @PostMapping("/user")
    @ResponseStatus(HttpStatus.CREATED)
    public void createUser(
            @RequestBody SignUpRequest request) {
        authUserService.userSignUp(request);
    }

    /**
     * 로그인
     * @param request : 로그인에 필요한 유저 정보 (이메일, 비밀번호)
     * @return : JWT 토큰 발송
     */
    @PostMapping("/auth/login/user")
    @ResponseStatus(HttpStatus.OK)
    public SignInResponse signInUser(@RequestBody SignInRequest request) {
        return this.authUserService.getJwtToken(request);
    }
}
