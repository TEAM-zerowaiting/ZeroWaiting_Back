package com.zerowaiting.zwapi.support.user.inquiry.applications;

import com.zerowaiting.zwapi.global.util.img.ImgData;
import com.zerowaiting.zwapi.global.util.img.ImgStore;
import com.zerowaiting.zwapi.member.user.shared.domain.User;
import com.zerowaiting.zwapi.member.user.shared.infrasturctures.UserRepository;
import com.zerowaiting.zwapi.support.user.inquiry.domain.ImprovementInquiry;
import com.zerowaiting.zwapi.support.user.inquiry.domain.PersonalInquiry;
import com.zerowaiting.zwapi.support.user.inquiry.dto.ImprovementRequest;
import com.zerowaiting.zwapi.support.user.inquiry.dto.PersonalRequest;
import com.zerowaiting.zwapi.support.user.inquiry.infrastructures.ImprovementInquiryRepository;
import com.zerowaiting.zwapi.support.user.inquiry.infrastructures.InquiryRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

import static com.zerowaiting.zwapi.global.util.identity.CheckRole.checkUser;
import static com.zerowaiting.zwapi.global.util.identity.IdentityGetterUtil.getIdentityInfo;

@Service
@RequiredArgsConstructor
@Transactional
public class InquiryService {
    private final InquiryRepository inquiryRepository;
    private final ImprovementInquiryRepository improvementInquiryRepository;
    private final ImgStore imgStore;
    private final UserRepository userRepository;

    public void createPersonalInquiry(PersonalRequest request, MultipartFile imgFile) {
        checkUser();
        Long userId = getIdentityInfo().getId();

        User user = userRepository.findById(userId)
                .orElseThrow(()->new IllegalArgumentException("해당 유저를 찾을 수 없습니다."));

        ImgData imgData = null;

        //이미지가 첨부되었을 경우 로컬에 저장
        if(imgFile != null && !imgFile.isEmpty()){
            List<ImgData> savedImages = imgStore.getStorageSubFileName(List.of(imgFile), "personal");
            if(!savedImages.isEmpty()){
                imgData = savedImages.get(0);
            }
        }

        //엔티티 생성 및 DB 저장
        PersonalInquiry inquiry = PersonalInquiry.builder()
                .user(user)
                .title(request.getTitle())
                .text(request.getText())
                .imgName(imgData != null ? imgData.getImgName() : null)
                .imgPath(imgData != null ? imgData.getImgPath() : null)
                .build();

        inquiryRepository.save(inquiry);
    }

    public void createImprovementInquiry(ImprovementRequest request, MultipartFile imgFile) {
        checkUser();
        Long userId = getIdentityInfo().getId();

        User user = userRepository.findById(userId)
                .orElseThrow(()->new IllegalArgumentException("해당 유저를 찾을 수 없습니다."));

        ImgData imgData = null;

        //이미지가 첨부되었을 경우 로컬에 저장(타입을 "improvement"로 지정)
        if(imgFile != null && !imgFile.isEmpty()){
            // ImgStore의 switch문에 맞춰 "improvement"라는 키워드를 넘깁니다.
            List<ImgData> savedImgs = imgStore.getStorageSubFileName(List.of(imgFile), "improvement");
            if(!savedImgs.isEmpty()){
                imgData = savedImgs.get(0);
            }
        }

        ImprovementInquiry inquiry = ImprovementInquiry.builder()
                .user(user)
                .title(request.getTitle())
                .text(request.getText())
                .imgName(imgData != null ? imgData.getImgName() : null)
                .imgPath(imgData != null ? imgData.getImgPath() : null)
                .build();

        improvementInquiryRepository.save(inquiry);
    }
}
