package com.zerowaiting.zwapi.member.manager.interfaces;

import com.zerowaiting.zwapi.member.manager.applications.AuthManagerService;
import com.zerowaiting.zwapi.member.manager.dto.SignInResponse;
import com.zerowaiting.zwapi.member.shared.dto.sign.SignInRequest;
import com.zerowaiting.zwapi.member.manager.dto.SignUpRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/members")
@RequiredArgsConstructor
public class AuthManagerController {
    private final AuthManagerService authManagerService;

    @PostMapping("/manager")
    @ResponseStatus(HttpStatus.CREATED)
    public void createManager(
            @RequestPart("img") MultipartFile img,
            @Valid @RequestPart("request") SignUpRequest request) {
        System.out.println("0");
        authManagerService.managerSignUp(img, request);
    }

    /**
     * 로그인
     * @param request : 로그인에 필요한 유저 정보 (이메일, 비밀번호)
     * @return : JWT 토큰 발송
     */
    @PostMapping("/auth/login/manager")
    @ResponseStatus(HttpStatus.OK)
    public SignInResponse signInManager(@RequestBody SignInRequest request) {
        return this.authManagerService.getManagerToken(request);
    }
}
