package com.zerowaiting.zwapi.llm.reservation.tools;

import com.zerowaiting.zwapi.llm.shared.tool.Tool;
import com.zerowaiting.zwapi.store.manager.storeMgmt.domain.Store;
import com.zerowaiting.zwapi.store.manager.storeMgmt.infrastructures.StoreRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class CreateReservationTool implements Tool {

    private final StoreRepository storeRepository;

    @Override
    public String name() {
        return "createReservation";
    }

    @Override
    public String description() {
        return "예약 정보를 임시로 기록하고 사용자에게 앱에서 메뉴 선택 및 결제를 완료하도록 안내합니다. " +
               "실제 예약 확정은 앱 UI에서 메뉴 선택 + 제로페이 결제까지 마쳐야 완료됩니다.";
    }

    @Override
    public Map<String, Object> parametersSchema() {
        return Map.of(
                "type", "object",
                "properties", Map.of(
                        "restaurantName", Map.of(
                                "type", "string",
                                "description", "식당명 (부분 일치)"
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
        String restaurantName = String.valueOf(args.get("restaurantName"));
        List<Store> matches = storeRepository.findTop5ByNameContainingIgnoreCase(restaurantName);

        if (matches.isEmpty()) {
            return Map.of(
                    "status", "NOT_FOUND",
                    "query", restaurantName,
                    "message", "검색된 가게가 없습니다."
            );
        }

        if (matches.size() > 1) {
            List<Map<String, Object>> candidates = matches.stream()
                    .map(s -> {
                        Map<String, Object> m = new LinkedHashMap<>();
                        m.put("storeId", s.getId());
                        m.put("name", s.getName());
                        m.put("address", s.getAddress());
                        return m;
                    })
                    .toList();
            return Map.of(
                    "status", "AMBIGUOUS",
                    "query", restaurantName,
                    "candidates", candidates,
                    "message", "여러 가게가 검색됐습니다. 사용자에게 어느 가게인지 확인하세요."
            );
        }

        Store store = matches.get(0);
        return Map.of(
                "status", "PENDING_USER_ACTION",
                "storeId", store.getId(),
                "storeName", store.getName(),
                "date", String.valueOf(args.get("date")),
                "time", String.valueOf(args.get("time")),
                "partySize", args.get("partySize"),
                "userMessage", "예약 정보가 준비되었습니다. 메뉴 선택 및 제로페이 결제는 앱 화면에서 완료해 주세요.",
                "note", "현재 버전에서는 챗봇에서 직접 예약을 확정할 수 없으며, 사용자에게 앱으로 안내합니다."
        );
    }
}