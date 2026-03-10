package com.zerowaiting.zwapi.global.email.applications;

import com.zerowaiting.zwapi.global.email.dto.CodeSenderDto;
import com.zerowaiting.zwapi.global.email.dto.HtmlEmailDto;
import com.zerowaiting.zwapi.global.email.dto.TxtEmailDto;
import org.springframework.stereotype.Service;

@Service
public interface MailSendService {
    void sendCodeEmail(CodeSenderDto mailRequestDto);
    void sendTxtEmail(TxtEmailDto mailTxtSendDto);
    void sendHtmlEmail(HtmlEmailDto mailHtmlSendDto);
}
