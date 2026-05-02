package com.zerowaiting.zwapi.member.user.profile.applications;

import com.zerowaiting.zwapi.member.user.profile.dto.NicknameUpdaterRequest;
import com.zerowaiting.zwapi.member.user.profile.dto.ProfileResponse;
import com.zerowaiting.zwapi.member.user.shared.domain.User;
import com.zerowaiting.zwapi.member.user.shared.infrasturctures.UserRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import static com.zerowaiting.zwapi.global.util.identity.CheckRole.checkUser;
import static com.zerowaiting.zwapi.global.util.identity.IdentityGetterUtil.getIdentityInfo;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProfileService {
    private final UserRepository userRepository;
    private final ModelMapper modelMapper;

    public ProfileResponse getMyProfile() {
        checkUser();
        Long userId = getIdentityInfo().getId();

        User user = userRepository.findById(userId)
                .orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND, "존재하지 않는 유저입니다."));

        return modelMapper.map(user, ProfileResponse.class);

    }

    @Transactional
    public void updateNickname(String newNickname){
        checkUser();
        Long userId = getIdentityInfo().getId();

        //중복 닉네임 체크
        if(userRepository.existsByNickname(newNickname)){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "이미 사용 중인 닉네임입니다. 닉네임 변경에 실패하였습니다.");
        }

        //유저 조회
        User user = userRepository.findById(userId)
                .orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND, "존재하지 않는 유저입니다."));

        //닉네임 변경
        user.setNickname(newNickname);

        //transaction 어노테이션이 적용해줌.
        //userRepository.save(user);
    }
}
