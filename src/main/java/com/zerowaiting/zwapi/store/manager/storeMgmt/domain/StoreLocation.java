package com.zerowaiting.zwapi.store.manager.storeMgmt.domain;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.GeoSpatialIndexType;
import org.springframework.data.mongodb.core.index.GeoSpatialIndexed;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import org.springframework.data.mongodb.core.geo.GeoJsonPoint;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import java.time.LocalDateTime;

@Document(collection = "store_locations") // MongoDB 컬렉션 명시
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class StoreLocation {

    @Id
    private String id;

    @Field("store_id")
    private Long storeId;

    @GeoSpatialIndexed(type = GeoSpatialIndexType.GEO_2DSPHERE)
    private GeoJsonPoint location;

    @CreatedDate
    private LocalDateTime createdAt;

    @LastModifiedDate
    private LocalDateTime updatedAt;

    public StoreLocation(Long storeId, double longitude, double latitude) {
        this.storeId = storeId;
        this.location = new GeoJsonPoint(longitude, latitude);
    }
}
