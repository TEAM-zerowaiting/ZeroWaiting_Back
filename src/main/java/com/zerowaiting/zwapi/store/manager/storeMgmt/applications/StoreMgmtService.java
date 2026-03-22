package com.zerowaiting.zwapi.store.manager.storeMgmt.applications;

import com.zerowaiting.zwapi.global.enums.RoleType;
import com.zerowaiting.zwapi.global.exception.NotFoundException;
import com.zerowaiting.zwapi.global.exception.UnauthorizedException;
import com.zerowaiting.zwapi.global.util.identity.Identity;
import com.zerowaiting.zwapi.store.manager.storeMgmt.domain.*;
import com.zerowaiting.zwapi.store.manager.storeMgmt.dto.*;
import com.zerowaiting.zwapi.store.manager.storeMgmt.infrastructures.*;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Service;

import java.util.List;

import static com.zerowaiting.zwapi.global.util.identity.IdentityGetterUtil.getIdentityInfo;

@Service
@RequiredArgsConstructor
public class StoreMgmtService {
    private final MongoTemplate mongoTemplate;
    private final StoreRepository storeRepository;
    private final StoreThumbnailRepository thumbnailRepository;
    private final StorePaymentMethodRepository paymentMethodRepository;
    private final StoreAmenityRepository amenityRepository;
    private final StoreEventRepository eventRepository;
    private final ModelMapper modelMapper;


    public String createStoreLocation(Long storeId, double longitude, double latitude) {
        StoreLocation storeLocation = new StoreLocation(storeId, longitude, latitude);
        StoreLocation savedLocation = mongoTemplate.insert(storeLocation);
        return savedLocation.getId();
    }

    public AllInfoResponse findStoreInfo(Long storeId) {
        Identity identity = getIdentityInfo();

        if (!identity.getRole().equals(RoleType.ROLE_MANAGER))
            throw new UnauthorizedException("접근 권한이 없습니다.");

        Store store = storeRepository.findByManagerId(identity.getId())
                .orElseThrow(() -> new NotFoundException("등록된 가게가 없습니다."));

        if (!store.getId().equals(storeId))
            throw new UnauthorizedException("해당 가게에 대한 접근 권한이 없습니다.");

        List<StoreThumbnail> thumbnails = thumbnailRepository.findByStoreId(storeId);
        List<StorePaymentMethod> paymentMethods = paymentMethodRepository.findByStoreId(storeId);
        List<StoreAmenity> amenities = amenityRepository.findByStoreId(storeId);
        List<StoreDiscountEvent> discountEvents = eventRepository.findByStoreId(storeId);

        return AllInfoResponse.builder()
                .storeMgmtInfoDto(modelMapper.map(store, StoreMgmtInfoDto.class))
                .thumbnails(thumbnails.stream().map(t -> modelMapper.map(t, StoreThumbnailDto.class)).toList())
                .paymentMethods(paymentMethods.stream().map(p -> modelMapper.map(p, StorePaymentMethodDto.class)).toList())
                .amenities(amenities.stream().map(a -> modelMapper.map(a, StoreAmenityDto.class)).toList())
                .discountEvents(discountEvents.stream().map(d -> modelMapper.map(d, StoreDiscountEventDto.class)).toList())
                .build();
    }
}
