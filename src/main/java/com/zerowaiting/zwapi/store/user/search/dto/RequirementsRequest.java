package com.zerowaiting.zwapi.store.user.search.dto;

import com.zerowaiting.zwapi.global.enums.StoreCategoryEnum;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class RequirementsRequest {
    private Integer headCount;
    private StoreCategoryEnum mainCategory;
    private Boolean aroundMe;
    private Double longitude;
    private Double latitude;
    private String region;
    private String classification;
    private Integer minPrice;
    private Integer maxPrice;
    private List<String> tableType;
    private List<String> amenities;
    private Boolean event;
    private String keyword;
}
