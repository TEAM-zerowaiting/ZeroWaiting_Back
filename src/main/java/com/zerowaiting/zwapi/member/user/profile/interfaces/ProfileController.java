package com.zerowaiting.zwapi.member.user.profile.interfaces;

import com.zerowaiting.zwapi.member.user.profile.applications.ProfileService;
import com.zerowaiting.zwapi.member.user.profile.dto.ProfileResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/profile")
public class ProfileController {
    private final ProfileService profileService;

    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public ProfileResponse getMyProfile() {
        return profileService.getMyProfile();
    }
}
