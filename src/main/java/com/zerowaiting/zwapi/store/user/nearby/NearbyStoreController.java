package com.zerowaiting.zwapi.store.user.nearby;

import com.zerowaiting.zwapi.store.user.nearby.dto.NearbyResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/stores/nearby")
public class NearbyStoreController {
    private final NearbyStoreService nearbyStoreService;

    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public List<NearbyResponse> getNearbyStores(
            @RequestParam("longitude") Double longitude,
            @RequestParam("latitude") Double latitude) {

        return nearbyStoreService.getNearbyStores(longitude, latitude, 0L);
    }

    @GetMapping(params = "prev")
    @ResponseStatus(HttpStatus.OK)
    public List<NearbyResponse> getNearbyStores(
            @RequestParam("longitude") Double longitude,
            @RequestParam("latitude") Double latitude,
            @RequestParam("prev") Long prev) {

        return nearbyStoreService.getNearbyStores(longitude, latitude, prev);
    }
}
