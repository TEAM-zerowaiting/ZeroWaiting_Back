package com.zerowaiting.zwapi.support.user.announcement.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AnnouncementDetailResponse {
    private Long announcementId;
    private String title;
    private LocalDate date;
    private String text;
    private String imgName;
    private String imgPath;

}
