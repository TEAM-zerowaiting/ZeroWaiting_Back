package com.zerowaiting.zwapi.global.email.dto;

import lombok.Builder;

public record TxtEmailDto(String email, String subject, String content) {
    @Builder // 생성자에 붙이면, 빌더 패턴을 통해 생성할 수 있는 필드를 제한.
    // 현재는 모든 필드를 주입하고 있지만, 특정 필드를 빼고 싶을 때 사용 가능
    public TxtEmailDto {}
}
