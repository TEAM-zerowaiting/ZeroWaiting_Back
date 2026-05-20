package com.zerowaiting.zwapi.reservation.manager.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Getter;
import org.springframework.stereotype.Service;

@Getter
@Builder
public class UserDto {
    private Long userId;
    // 1. 엔티티(User)와 똑같은 이름인 'id'로 변수명을 맞춥니다. (ModelMapper가 기뻐함)
    // 2. 대신 프론트엔드에 보낼 때(JSON)는 'userId'라는 이름표를 달아주라고 명령합니다.
//    @JsonProperty("userId")
//    private Long id;
    private String nickname;
    private String phoneNumber;
}
