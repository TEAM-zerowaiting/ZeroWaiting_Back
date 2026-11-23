package com.zerowaiting.zwapi.advertisement;

import com.zerowaiting.zwapi.advertisement.dto.HomeAdResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AdvertisementService {

    private AdvertisementRepository advertisementRepository;

    public HomeAdResponse getHomeAd() {
        Optional<Advertisement> advertisement = advertisementRepository.findById(1L);

        return HomeAdResponse.builder().imgPath(advertisement.get().getImgPath()).build();
    }
}
