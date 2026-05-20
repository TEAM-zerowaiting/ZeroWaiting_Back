package com.zerowaiting.zwapi.store.user.search.dto;

import com.zerowaiting.zwapi.store.manager.storeMgmt.domain.StoreThumbnail;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RequirementsResponse {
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
    private List<StoreThumbnail> thumbnails;
}
