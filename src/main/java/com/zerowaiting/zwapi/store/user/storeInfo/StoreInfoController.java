package com.zerowaiting.zwapi.store.user.storeInfo;

import com.zerowaiting.zwapi.store.user.storeInfo.dto.*;
import com.zerowaiting.zwapi.store.user.storeInfo.dto.availtable.AvailableTableTimeResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/store")
public class StoreInfoController {
    private final StoreInfoService storeInfoService;

    //가게 정보 홈 가져오기
    @GetMapping("/{storeId}/home")
    @ResponseStatus(HttpStatus.OK)
    public StoreInfoHomeResponse getStoreInfoHome(@PathVariable long storeId) {
        return storeInfoService.getStoreInfoHome(storeId);
    }

    //가게 이벤트,쿠폰 정보 불러오기
    @GetMapping("/{storeId}/event")
    @ResponseStatus(HttpStatus.OK)
    public DiscountEventResponse getStoreEvent(@PathVariable Long storeId) {
        return storeInfoService.getDiscountEvent(storeId);
    }

    //가게 정보 가져오기
    @GetMapping("/{storeId}/inform")
    @ResponseStatus(HttpStatus.OK)
    public StoreInfoResponse getStoreInfo(@PathVariable Long storeId) {
        return storeInfoService.getStoreInfo(storeId);
    }

    //금일 예약 가능한 테이블 및 시간대 불러오기
    @GetMapping("/{storeId}/available/today")
    @ResponseStatus(HttpStatus.OK)
    public AvailableTableTimeResponse getAvailableTableTimeToday(@PathVariable Long storeId) {
        return storeInfoService.getAvailableTableTimeToday(storeId);
    }

    //원하는 조건의 예약 가능한 테이블 및 시간대 불러오기
    @GetMapping("/{storeId}/available")
    @ResponseStatus(HttpStatus.OK)
    public AvailableTableTimeResponse getAvailableTableTime(@PathVariable Long storeId,
                                                                                                           @RequestBody AvailableConditionRequest request) {
        return storeInfoService.getAvailableTableTime(storeId, request);
    }

    //타임어택 정보 불러오기
    @GetMapping("/api/store/{storeId}/time-attack")
    @ResponseStatus(HttpStatus.OK)
    public TimeAttackMenuResponse getTimeAttackMenus(@PathVariable long storeId) {
        return storeInfoService.getTimeAttackMenus(storeId);
    }
}
