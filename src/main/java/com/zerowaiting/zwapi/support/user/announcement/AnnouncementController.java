package com.zerowaiting.zwapi.support.user.announcement;

import com.zerowaiting.zwapi.support.user.announcement.dto.AnnouncementsResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class AnnouncementController {
    private final AnnouncementService announcementService;

    @GetMapping("/api/announcements")
    @ResponseStatus(HttpStatus.OK)
    public AnnouncementsResponse getAnnouncements() {
        return announcementService.getAnnouncements();
    }
}
