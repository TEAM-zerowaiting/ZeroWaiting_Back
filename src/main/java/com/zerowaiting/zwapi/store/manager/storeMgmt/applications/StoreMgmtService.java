package com.zerowaiting.zwapi.store.manager.storeMgmt.applications;

import com.zerowaiting.zwapi.store.manager.storeMgmt.domain.StoreLocation;
import lombok.RequiredArgsConstructor;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class StoreMgmtService {
    private final MongoTemplate mongoTemplate;

    public String createStoreLocation(Long storeId, double longitude, double latitude) {
        StoreLocation storeLocation = new StoreLocation(storeId, longitude, latitude);
        StoreLocation savedLocation = mongoTemplate.insert(storeLocation);
        return savedLocation.getId();
    }
}
