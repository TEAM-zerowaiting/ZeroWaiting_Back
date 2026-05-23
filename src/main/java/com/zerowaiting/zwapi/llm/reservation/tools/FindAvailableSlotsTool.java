package com.zerowaiting.zwapi.llm.reservation.tools;

import com.zerowaiting.zwapi.llm.shared.tool.Tool;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Component
public class FindAvailableSlotsTool implements Tool {

    @Override
    public String name() {
        return "findAvailableSlots";
    }

    @Override
    public String description() {
        return "특정 식당의 특정 날짜에 예약 가능한 시간대를 조회합니다.";
    }

    @Override
    public Map<String, Object> parametersSchema() {
        return Map.of(
                "type", "object",
                "properties", Map.of(
                        "restaurantName", Map.of(
                                "type", "string",
                                "description", "식당명"
                        ),
                        "date", Map.of(
                                "type", "string",
                                "description", "예약 날짜 (YYYY-MM-DD 형식)"
                        ),
                        "partySize", Map.of(
                                "type", "integer",
                                "description", "예약 인원수"
                        )
                ),
                "required", List.of("restaurantName", "date", "partySize")
        );
    }

    @Override
    public Map<String, Object> execute(Map<String, Object> args) {
        return Map.of(
                "restaurantName", String.valueOf(args.get("restaurantName")),
                "date", String.valueOf(args.get("date")),
                "partySize", args.get("partySize"),
                "availableSlots", List.of("18:00", "18:30", "20:00", "20:30"),
                "note", "STUB: 실제 DB 미연동 — 다음 단계에서 ReserveService 연결 예정"
        );
    }
}