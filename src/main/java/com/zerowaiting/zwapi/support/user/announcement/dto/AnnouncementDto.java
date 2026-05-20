package com.zerowaiting.zwapi.support.user.announcement.dto;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDate;

@Getter
@Builder
public class AnnouncementDto {
    private Long announcementId;
    private String title;
    private LocalDate date;
}
