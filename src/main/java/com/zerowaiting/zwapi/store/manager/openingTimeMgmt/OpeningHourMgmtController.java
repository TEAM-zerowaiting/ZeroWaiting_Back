package com.zerowaiting.zwapi.store.manager.openingTimeMgmt;

import com.zerowaiting.zwapi.store.manager.openingTimeMgmt.dto.OpeningHoursGetterResponse;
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

    @GetMapping("/{storeId}/openinghours")
    @ResponseStatus(HttpStatus.OK)
    public OpeningHoursGetterResponse getOpeningHours(@PathVariable Long storeId) {
        return openingHourMgmtService.getOpeningHoursInfo(storeId);
    }

    @PostMapping("/{storeId}/openinghours/register")
    @ResponseStatus(HttpStatus.CREATED)
    public void registerOpeningHours(@PathVariable Long storeId, @RequestBody StoreOpeningHourDto request) {
        openingHourMgmtService.registerOpeningHours(storeId, request);
    }

    @PutMapping("/{storeId}/openinghours/edit")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void updateOpeningHours(@PathVariable Long storeId, @RequestBody StoreOpeningHourDto request) {
        openingHourMgmtService.updateOpeningHours(storeId, request);
    }

    @DeleteMapping("/openinghours/{openingHoursId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteOpeningHours(@PathVariable Long openingHoursId) {
        openingHourMgmtService.deleteOpeningHours(openingHoursId);
    }
}
