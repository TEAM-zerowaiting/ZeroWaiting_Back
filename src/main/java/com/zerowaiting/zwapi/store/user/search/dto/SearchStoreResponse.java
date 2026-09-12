package com.zerowaiting.zwapi.store.user.search.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SearchStoreResponse {
    private List<RequirementsDto> requirementsDtoList;
    private List<Map<Long, Long>> wishList;
}
