package com.zerowaiting.zwapi.support.user.inquiry.interfaces;

import com.zerowaiting.zwapi.support.user.inquiry.applications.InquiryService;
import com.zerowaiting.zwapi.support.user.inquiry.dto.ImprovementRequest;
import com.zerowaiting.zwapi.support.user.inquiry.dto.PersonalRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequiredArgsConstructor
public class InquiryController {
    private final InquiryService inquiryService;

    //1:1 문의
    @PostMapping("/api/inquiry/personal")
    @ResponseStatus(HttpStatus.CREATED)
    // 이미지는 선택(선택적 첨부)이므로 required = false 처리
    // JSON 데이터는 필수이므로 required 속성 생략(기본값 true)
    public void createPersonalInquiry(
            @RequestPart(value = "inquiryImg", required = false)MultipartFile inquiryImg,
            @RequestPart(value = "inquiryDto")PersonalRequest inquiryDto
            ) {
        inquiryService.createPersonalInquiry(inquiryDto, inquiryImg);
    }

    //개선 제안
    @PostMapping("/api/inquiry/improvement")
    @ResponseStatus(HttpStatus.CREATED)
    public void createImprovementInquiry(
            @RequestPart(value = "inquiryImg", required = false) MultipartFile inquiryImg,
            @RequestPart(value = "inquiryDto")ImprovementRequest inquiryDto
            ){
        inquiryService.createImprovementInquiry(inquiryDto, inquiryImg);
    }
}
