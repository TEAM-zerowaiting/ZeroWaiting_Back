package com.zerowaiting.zwapi.store.user.search.dto;

import com.zerowaiting.zwapi.global.enums.StoreCategoryEnum;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Getter
@Setter
public class RequirementsRequest {
    private String searchWord;
    private Integer headCount;
    private LocalDate date;
    private LocalTime time;
    private StoreCategoryEnum mainCategory;
    private Boolean nearby;
    private Double longitude;
    private Double latitude;
    private Integer minPrice;
    private Integer maxPrice;
    private Boolean event;
}
