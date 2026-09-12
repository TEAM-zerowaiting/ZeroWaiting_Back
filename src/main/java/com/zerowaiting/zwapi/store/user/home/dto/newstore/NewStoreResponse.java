package com.zerowaiting.zwapi.store.user.home.dto.newstore;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class NewStoreResponse {
    @JsonProperty("storeId")
    private Long id;
    private String name;
    private Integer distance;
    private String discountEvent;
    private String intro;
    private String imgName;
    private String imgPath;
}
