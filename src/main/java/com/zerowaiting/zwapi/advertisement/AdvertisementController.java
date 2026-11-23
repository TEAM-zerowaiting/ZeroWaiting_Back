package com.zerowaiting.zwapi.advertisement;

import com.zerowaiting.zwapi.advertisement.dto.HomeAdResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/ad")
public class AdvertisementController {
    private final AdvertisementService advertisementService;

    @GetMapping("/home")
    @ResponseStatus(HttpStatus.OK)
    public HomeAdResponse getHomeAd() {
        return advertisementService.getHomeAd();
    }
}
