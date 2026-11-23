package com.zerowaiting.zwapi.support.user.announcement;

import com.zerowaiting.zwapi.support.user.announcement.dto.AnnouncementDetailResponse;
import com.zerowaiting.zwapi.support.user.announcement.dto.AnnouncementsResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequiredArgsConstructor
public class AnnouncementController {
    private final AnnouncementService announcementService;

    @GetMapping("/api/announcements")
    @ResponseStatus(HttpStatus.OK)
    public AnnouncementsResponse getAnnouncements() {
        return announcementService.getAnnouncements();
    }

    @GetMapping("/api/announcement/{announcementId}")
    @ResponseStatus(HttpStatus.OK)
    public AnnouncementDetailResponse getAnnouncementDetail(@PathVariable Long announcementId){
        return announcementService.getAnnouncementDetail(announcementId);
    }

    // IllegalArgumentException 에러 발생 시 명세서와 동일한 JSON 형태로 400 Bad Request 반환
    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, String> handleIllegalArgumentException(IllegalArgumentException e) {
        Map<String, String> errorResponse = new HashMap<>();
        errorResponse.put("error", e.getMessage());
        return errorResponse;
    }
}
