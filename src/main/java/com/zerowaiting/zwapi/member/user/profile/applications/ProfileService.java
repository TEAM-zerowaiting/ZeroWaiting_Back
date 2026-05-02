package com.zerowaiting.zwapi.member.user.profile.applications;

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
}
