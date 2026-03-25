package com.zerowaiting.zwapi.store.manager.openingTimeMgmt;

import com.zerowaiting.zwapi.store.manager.openingTimeMgmt.dto.OHTGetterResponse;
import com.zerowaiting.zwapi.store.manager.openingTimeMgmt.dto.StoreOpeningHourDto;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/store")
@RequiredArgsConstructor
public class OpeningHourMgmtController {
    private final OpeningHourMgmtService openingHourMgmtService;

    @GetMapping("/{storeId}/openinghours-table")
    @ResponseStatus(HttpStatus.OK)
    public OHTGetterResponse getOpeningHoursAndTables(@RequestParam Long storeId) {
        return openingHourMgmtService.getOpeningHoursAndTablesInfo(storeId);
    }

    @PostMapping("/{storeId}/upload/openinghours")
    @ResponseStatus(HttpStatus.CREATED)
    public void registerOpeningHours(@RequestParam Long storeId, @RequestBody StoreOpeningHourDto request) {
        openingHourMgmtService.registerOpeningHours(storeId, request);
    }

    @PutMapping("/{storeId}/edit/openinghours")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void updateOpeningHours(@RequestParam Long storeId, @RequestBody List<StoreOpeningHourDto> request) {
        openingHourMgmtService.updateOpeningHours(storeId, request);
    }

    @DeleteMapping("/openinghours/{openingHoursId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteOpeningHours(@RequestParam Long openingHoursId) {
        openingHourMgmtService.deleteOpeningHours(openingHoursId);
    }
}
