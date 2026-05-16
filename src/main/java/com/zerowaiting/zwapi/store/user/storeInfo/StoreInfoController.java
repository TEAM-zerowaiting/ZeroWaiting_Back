package com.zerowaiting.zwapi.store.user.storeInfo;

import com.zerowaiting.zwapi.store.user.storeInfo.dto.AvailableTableTimeTodayResponse;
import com.zerowaiting.zwapi.store.user.storeInfo.dto.DiscountEventResponse;
import com.zerowaiting.zwapi.store.user.storeInfo.dto.StoreInfoHomeResponse;
import com.zerowaiting.zwapi.store.user.storeInfo.dto.StoreInfoResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class StoreInfoController {
    private final StoreInfoService storeInfoService;

    //가게 정보 홈 가져오기
    @GetMapping("/api/store/{storeId}/home")
    @ResponseStatus(HttpStatus.OK)
    public StoreInfoHomeResponse getStoreInfoHome(@PathVariable long storeId) {
        return storeInfoService.getStoreInfoHome(storeId);
    }

    //가게 이벤트,쿠폰 정보 불러오기
    @GetMapping("/api/store/{storeId}/event")
    @ResponseStatus(HttpStatus.OK)
    public DiscountEventResponse getStoreEvent(@PathVariable Long storeId) {
        return storeInfoService.getDiscountEvent(storeId);
    }

    //가게 정보 가져오기
    @GetMapping("/api/store/{storeId}/inform")
    @ResponseStatus(HttpStatus.OK)
    public StoreInfoResponse getStoreInfo(@PathVariable Long storeId) {
        return storeInfoService.getStoreInfo(storeId);
    }

    //금일 예약 가능한 테이블 및 시간대 불러오기
    @GetMapping("/api/store/{storeId}/available/today")
    @ResponseStatus(HttpStatus.OK)
    public AvailableTableTimeTodayResponse getAvailableTableTimeToday(@PathVariable Long storeId) {
        return storeInfoService.getAvailableTableTimeToday(storeId);
    }

}
