package com.zerowaiting.zwapi.global.email.interfaces;

import com.zerowaiting.zwapi.global.email.applications.MailSendService;
import com.zerowaiting.zwapi.global.email.dto.CodeSenderDto;
import com.zerowaiting.zwapi.global.email.dto.HtmlEmailDto;
import com.zerowaiting.zwapi.global.email.dto.TxtEmailDto;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/email")
@RequiredArgsConstructor
public class MailSendController {
    private final MailSendService mailSendService;

    /**
     * 인증 코드 전송
     * @param codeSenderDto
     */
    @PostMapping("/code")
    @ResponseStatus(HttpStatus.OK)
    public void sendCodeEmail(@RequestBody CodeSenderDto dto) {
        mailSendService.sendCodeEmail(dto);
    }


    /**
     * 텍스트 이메일 전송
     * @param txtEmailDto
     */
    @PostMapping("/txt")
    @ResponseStatus(HttpStatus.OK)
    public void sendTxtEmail(@RequestBody TxtEmailDto txtEmailDto) {
        mailSendService.sendTxtEmail(txtEmailDto);
    }

    /**
     * HTML 구성 기반 이메일 전송
     * @param htmlSendDto
     */
    @PostMapping("/html")
    @ResponseStatus(HttpStatus.OK)
    public void sendHtmlEmail(@RequestBody HtmlEmailDto htmlSendDto) {
        mailSendService.sendHtmlEmail(htmlSendDto);
    }
}
