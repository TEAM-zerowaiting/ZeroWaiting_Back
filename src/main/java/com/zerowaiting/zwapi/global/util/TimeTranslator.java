package com.zerowaiting.zwapi.global.util;

import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;

@Component
public class TimeTranslator {

    public LocalDateTime translateStringToTime(String timestamp) {
        return Instant.parse(timestamp)
                .atZone(ZoneId.of("Asia/Seoul"))
                .toLocalDateTime();
    }
}
