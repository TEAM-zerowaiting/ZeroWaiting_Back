package com.zerowaiting.zwapi.llm.reservation.tools;

import com.zerowaiting.zwapi.llm.shared.tool.Tool;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Component
public class CreateReservationTool implements Tool {

    @Override
    public String name() {
        return "createReservation";
    }

    @Override
    public String description() {
        return "예약을 생성합니다. 사용자에게 모든 정보를 확인받은 후에만 호출하세요.";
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
                                "description", "예약 날짜 (YYYY-MM-DD)"
                        ),
                        "time", Map.of(
                                "type", "string",
                                "description", "예약 시간 (HH:mm 24시간)"
                        ),
                        "partySize", Map.of(
                                "type", "integer",
                                "description", "예약 인원수"
                        )
                ),
                "required", List.of("restaurantName", "date", "time", "partySize")
        );
    }

    @Override
    public Map<String, Object> execute(Map<String, Object> args) {
        String reservationId = "STUB-" + UUID.randomUUID().toString().substring(0, 8);
        return Map.of(
                "success", true,
                "reservationId", reservationId,
                "restaurantName", String.valueOf(args.get("restaurantName")),
                "date", String.valueOf(args.get("date")),
                "time", String.valueOf(args.get("time")),
                "partySize", args.get("partySize"),
                "note", "STUB: 실제 예약은 생성되지 않았습니다 — 다음 단계에서 ReserveService 연결 예정"
        );
    }
}