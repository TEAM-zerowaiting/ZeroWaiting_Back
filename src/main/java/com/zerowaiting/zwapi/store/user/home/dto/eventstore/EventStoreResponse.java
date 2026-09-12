package com.zerowaiting.zwapi.store.user.home.dto.eventstore;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;


@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class EventStoreResponse {
    @JsonProperty("storeId")
    private Long id;
    private String name;
    private Integer distance;
    private String discountEvent;
    private String intro;
    private String imgName;
    private String imgPath;
}
