package com.zerowaiting.zwapi.member.user.profile.interfaces;

import com.zerowaiting.zwapi.member.user.profile.applications.ProfileService;
import com.zerowaiting.zwapi.member.user.profile.dto.NicknameUpdaterRequest;
import com.zerowaiting.zwapi.member.user.profile.dto.ProfileResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/profile")
public class ProfileController {
    private final ProfileService profileService;

    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    //프로필 불러오기
    public ProfileResponse getMyProfile() {
        return profileService.getMyProfile();
    }

    @PatchMapping("/nickname")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void updateNickname(@RequestBody NicknameUpdaterRequest request){
        profileService.updateNickname(request.getNickname());
    }
}
