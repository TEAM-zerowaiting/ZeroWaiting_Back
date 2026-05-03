package com.zerowaiting.zwapi.support.user.announcement.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

@Getter
@AllArgsConstructor
public class AnnouncementsResponse {
    private List<AnnouncementDto> announcements;
}
