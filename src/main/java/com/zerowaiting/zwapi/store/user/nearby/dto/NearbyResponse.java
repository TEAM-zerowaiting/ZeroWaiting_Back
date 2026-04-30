package com.zerowaiting.zwapi.store.user.nearby.dto;

import com.zerowaiting.zwapi.store.manager.storeMgmt.dto.StoreThumbnailDto;
import lombok.*;

import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NearbyResponse {
    private Long storeId;
    private Boolean isActive;
    private String name;
    private String category;
    private Integer distance; // m 단위
    private String todayOpeningTime;
    private String event;
    private String intro;
    private List<String> amenities;
    private Boolean isDibs;
    private Double longitude;
    private Double latitude;
    private List<StoreThumbnailDto> thumbnails;
}
