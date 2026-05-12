package com.zerowaiting.zwapi.store.user.storeInfo;

import com.zerowaiting.zwapi.store.user.storeInfo.dto.StoreInfoHomeResponse;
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

    @GetMapping("/api/store/{storeId}/home")
    @ResponseStatus(HttpStatus.OK)
    public StoreInfoHomeResponse getStoreInfoHome(@PathVariable long storeId) {
        return storeInfoService.getStoreInfoHome(storeId);
    }

}
