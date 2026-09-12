package com.zerowaiting.zwapi.store.user.search.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RequirementsDto {
    private Long storeId;
    private Boolean isActive;
    private String name;
    private String region;
    private Float longitude;
    private Float latitude;
    private String category;
    private Integer distance; // m 단위
    private Boolean isLiked;
    private String openTime;
    private String closeTime;
    private String event;
    private String intro;
    private String description;
    private List<String> amenities;
    private List<String> thumbnails;
}
