package com.zerowaiting.zwapi.llm.reservation.tools;

import com.zerowaiting.zwapi.llm.shared.tool.Tool;
import com.zerowaiting.zwapi.store.manager.storeMgmt.domain.Store;
import com.zerowaiting.zwapi.store.manager.storeMgmt.infrastructures.StoreRepository;
import com.zerowaiting.zwapi.store.user.storeInfo.StoreInfoService;
import com.zerowaiting.zwapi.store.user.storeInfo.dto.AvailableConditionRequest;
import com.zerowaiting.zwapi.store.user.storeInfo.dto.availtable.AvailableTableTime;
import com.zerowaiting.zwapi.store.user.storeInfo.dto.availtable.AvailableTableTimeResponse;
import com.zerowaiting.zwapi.store.user.storeInfo.dto.availtable.TimeslotDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

@Slf4j
@Component
@RequiredArgsConstructor
public class FindAvailableSlotsTool implements Tool {

    private static final int DEFAULT_OCCUPIED_MINUTES = 120;
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm");

    private final StoreRepository storeRepository;
    private final StoreInfoService storeInfoService;

    @Override
    public String name() {
        return "findAvailableSlots";
    }

    @Override
    public String description() {
        return "식당 이름과 예약 정보로 가능한 시간대를 조회합니다. 식당 검색과 가용 시간대 조회를 한 번에 처리합니다.";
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
                                "description", "희망 예약 시간 (HH:mm 24시간)"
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
        String date = String.valueOf(args.get("date"));
        String time = String.valueOf(args.get("time"));
        int partySize = ((Number) args.get("partySize")).intValue();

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

        AvailableConditionRequest req = new AvailableConditionRequest();
        req.setDate(date);
        req.setTime(time);
        req.setOccupiedTime(DEFAULT_OCCUPIED_MINUTES);
        req.setHeadCount(partySize);

        AvailableTableTimeResponse response;
        try {
            response = storeInfoService.getAvailableTableTime(store.getId(), req);
        } catch (Exception e) {
            log.error("getAvailableTableTime failed. storeId={} date={} time={} partySize={}",
                    store.getId(), date, time, partySize, e);
            return Map.of(
                    "status", "LOOKUP_FAILED",
                    "storeId", store.getId(),
                    "storeName", store.getName(),
                    "date", date,
                    "message", "해당 날짜의 예약 가능 시간을 조회할 수 없습니다. 날짜가 올바른지 확인하거나 다른 날짜로 시도해 주세요."
            );
        }

        boolean requestedTimeAvailable = response.getAvailableTableTime().stream()
                .filter(t -> t.getTableCapacity() != null && t.getTableCapacity() >= partySize)
                .anyMatch(t -> Boolean.TRUE.equals(t.getCanReserve()));

        TreeMap<String, Integer> slotCounts = new TreeMap<>();
        for (AvailableTableTime table : response.getAvailableTableTime()) {
            if (table.getTableCapacity() == null || table.getTableCapacity() < partySize) continue;
            if (table.getTimeslotDtoList() == null) continue;

            for (TimeslotDto slot : table.getTimeslotDtoList()) {
                if (slot.getIsActive() == null || slot.getIsActive() != 0L) continue;
                String key = slot.getDateTime().toLocalTime().format(TIME_FORMAT);
                slotCounts.merge(key, 1, Integer::sum);
            }
        }

        List<Map<String, Object>> availableSlots = slotCounts.entrySet().stream()
                .map(e -> Map.<String, Object>of(
                        "time", e.getKey(),
                        "tablesAvailable", e.getValue()
                ))
                .toList();

        return Map.of(
                "status", "OK",
                "storeId", store.getId(),
                "storeName", store.getName(),
                "date", date,
                "requestedTime", time,
                "partySize", partySize,
                "requestedTimeAvailable", requestedTimeAvailable,
                "availableSlots", availableSlots
        );
    }
}