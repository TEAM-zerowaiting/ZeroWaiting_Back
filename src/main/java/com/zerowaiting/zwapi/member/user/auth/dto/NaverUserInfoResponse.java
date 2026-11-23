package com.zerowaiting.zwapi.member.user.auth.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import tools.jackson.databind.PropertyNamingStrategies;
import tools.jackson.databind.annotation.JsonNaming;

@Data
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public class NaverUserInfoResponse {

    @JsonProperty("response")
    private NaverResponse naverResponse;

    @Data
    @JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
    public static class NaverResponse {
        private String id;
        private String email;
        private String mobile;
    }
}
