package com.zerowaiting.zwapi.global.email.applications;

import com.zerowaiting.zwapi.global.email.dto.CodeSenderDto;
import com.zerowaiting.zwapi.global.email.dto.HtmlEmailDto;
import com.zerowaiting.zwapi.global.email.dto.TxtEmailDto;
import com.zerowaiting.zwapi.global.enums.RoleType;
import com.zerowaiting.zwapi.global.exception.NotFoundException;
import com.zerowaiting.zwapi.global.exception.UnauthorizedException;
import com.zerowaiting.zwapi.global.redis.RedisService;
import com.zerowaiting.zwapi.global.util.identity.Identity;
import com.zerowaiting.zwapi.member.manager.infrastructures.AuthManagerPWRepository;
import com.zerowaiting.zwapi.member.user.shared.infrasturctures.UserRepository;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.springframework.util.StreamUtils;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.io.IOException;
import java.security.SecureRandom;
import java.util.Base64;

import static com.zerowaiting.zwapi.global.util.identity.IdentityGetterUtil.getIdentityInfo;

@Service
@RequiredArgsConstructor
public class MailSendServiceImpl implements MailSendService {
    private final JavaMailSender mailSender;
    private final TemplateEngine templateEngine;
    private final RedisService redisService;
    private final AuthManagerPWRepository managerPWRepository;
    private final UserRepository userRepository;

    @Value("${spring.mail.username}")
    private String EMAIL_SENDER;

    @Value("${spring.data.redis.timeout}")
    private Long REDIS_TIMEOUT;

    /**
     * 인증 코드 메일 발송
     * @param codeSenderDto
     */
    @Override
    public void sendCodeEmail(CodeSenderDto codeSenderDto) {
        // 받은 이메일과 본인의 이메일이 일치하는지 검증
        Identity identity = getIdentityInfo();

        if (identity.getRole().equals(RoleType.ROLE_MANAGER)) {
            if (!managerPWRepository.existsById(identity.getId())) {
                throw new NotFoundException("이메일이 존재하지 않습니다.");
            }
        } else if (identity.getRole().equals(RoleType.ROLE_USER)) {
            if (!userRepository.existsById(identity.getId())) {
                throw new NotFoundException("이메일이 존재하지 않습니다.");
            }
        }

        String code = String.format("%06d", new SecureRandom().nextInt(1_000_000));
        SimpleMailMessage smm = new SimpleMailMessage();
        smm.setTo(codeSenderDto.email());
        smm.setFrom(EMAIL_SENDER);
        smm.setSubject("인증코드 6자리");
        smm.setText(code);

        try {
            mailSender.send(smm);
            redisService.setValues(codeSenderDto.email(), code, REDIS_TIMEOUT);
            System.out.println("인증코드 전송 성공");
        } catch (MailException e) {
            System.out.println("[-] 인증코드 전송중에 오류가 발생하였습니다." + e.getMessage());
            throw e;
        }
    }

    /**
     * 텍스트 기반 메일 전송
     * @param txtEmailDto
     */
    @Override
    public void sendTxtEmail(TxtEmailDto txtEmailDto) {
        SimpleMailMessage smm = new SimpleMailMessage();
        smm.setTo(txtEmailDto.email());
        smm.setFrom(EMAIL_SENDER);
        smm.setSubject(txtEmailDto.subject());
        smm.setText(txtEmailDto.content());

        try {
            mailSender.send(smm);
            System.out.println("이메일 전송 성공");
        } catch (MailException e) {
            System.out.println("[-] 이메일 전송중에 오류가 발생하였습니다." + e.getMessage());
            throw e;
        }
    }

    /**
     * HTML 기반 메일 전송
     * @param mailHtmlSendDto
     */
    @Override
    public void sendHtmlEmail(HtmlEmailDto mailHtmlSendDto) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            Context context = new Context();
            context.setVariable("subject", mailHtmlSendDto.subject());
            context.setVariable("message", mailHtmlSendDto.content());
            if (mailHtmlSendDto.target().equals("user")) {
                context.setVariable("userType", "일반 사용자");
            } else if (mailHtmlSendDto.target().equals("admin")) {
                context.setVariable("userType", "관리자");
            }

            String base64Image = getBase64EncodedImage("static/images/logo.png");
            context.setVariable("logoImage", base64Image);

            String htmlContent = templateEngine.process("email-template", context);
            helper.setTo(mailHtmlSendDto.email());
            helper.setSubject(mailHtmlSendDto.subject());
            helper.setText(htmlContent, true);
            helper.setFrom(EMAIL_SENDER);
            mailSender.send(message);
            System.out.println("Thymeleaf 템플릿 이메일 전송 성공!");
        } catch (MessagingException e) {
            System.out.println("[-] Thymeleaf 템플릿 이메일 전송 중 오류 발생: " + e.getMessage());
            throw new RuntimeException(e);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private String getBase64EncodedImage(String imagePath) throws IOException {
        Resource resource = new ClassPathResource(imagePath);
        byte[] bytes = StreamUtils.copyToByteArray(resource.getInputStream());
        return Base64.getEncoder().encodeToString(bytes);
    }
}

