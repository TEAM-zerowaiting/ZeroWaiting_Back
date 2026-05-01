package com.zerowaiting.zwapi.global.security.dto;

import java.time.ZonedDateTime;

public record TokenData(String token, ZonedDateTime expiredAt) {
}
