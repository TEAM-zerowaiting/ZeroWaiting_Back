package com.zerowaiting.zwapi.store.manager.storeMgmt.applications;

import com.zerowaiting.zwapi.global.enums.RoleType;
import com.zerowaiting.zwapi.global.exception.NotFoundException;
import com.zerowaiting.zwapi.global.exception.UnauthorizedException;
import com.zerowaiting.zwapi.global.util.identity.Identity;
import com.zerowaiting.zwapi.global.util.img.ImgData;
import com.zerowaiting.zwapi.global.util.img.ImgStore;
import com.zerowaiting.zwapi.store.manager.storeMgmt.domain.*;
import com.zerowaiting.zwapi.store.manager.storeMgmt.dto.*;
import com.zerowaiting.zwapi.store.manager.storeMgmt.infrastructures.*;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.*;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.stream.Collectors;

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
    private final ImgStore imgStore;


    public String createStoreLocation(Long storeId, double longitude, double latitude) {
        StoreLocation storeLocation = new StoreLocation(storeId, longitude, latitude);
        StoreLocation savedLocation = mongoTemplate.insert(storeLocation);
        return savedLocation.getId();
    }

    public AllInfoResponse findStoreInfo(Long storeId) {
        Store store = checkAuthorization(storeId);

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

    @Transactional
    public void updateStoreInfo(List<MultipartFile> imgs, EditInfoRequest request) {
        Store store = checkAuthorization(request.getStoreMgmtInfoDto().getId());

        StoreMgmtInfoDto dto = request.getStoreMgmtInfoDto();
        store.setName(dto.getName());
        store.setAddress(dto.getAddress());
        store.setAddressDetail(dto.getAddressDetail());
        store.setIntro(dto.getIntro());
        store.setExplanation(dto.getExplanation());
        store.setPhoneNumber(dto.getPhoneNumber());
        store.setCategory(dto.getCategory());
        store.setNote(dto.getNote());
        store.setCloseDate(dto.getCloseDate());
        store.setIsActive(dto.getIsActive());

        List<StoreThumbnail> thumbnails = thumbnailRepository.findByStoreId(store.getId());
        List<StorePaymentMethod> paymentMethods = paymentMethodRepository.findByStoreId(store.getId());
        List<StoreAmenity> amenities = amenityRepository.findByStoreId(store.getId());
        List<StoreDiscountEvent> discountEvents = eventRepository.findByStoreId(store.getId());

        // 1. 방어적 코드: 기존 DB 썸네일 리스트가 null이면 에러가 나지 않게 빈 리스트로 취급합니다.
        List<StoreThumbnail> safeThumbnails = (thumbnails != null) ? thumbnails : new ArrayList<>();

        if (request.getThumbnails() == null || request.getThumbnails().isEmpty()) {

            if (!safeThumbnails.isEmpty()) {
                List<ImgData> imgDataList = safeThumbnails.stream()
                        .map(th -> ImgData.builder()
                                .imgName(th.getImgName())
                                .imgPath(th.getImgPath())
                                .build())
                        .toList();

                imgStore.updateSubFileName(imgDataList, null, null);
                thumbnails.clear();
            }
        }
        else {
            Set<String> requestImgNames = new HashSet<>(request.getThumbnails());

            List<ImgData> keepList = safeThumbnails.stream()
                    .filter(th -> requestImgNames.contains(th.getImgName()))
                    .map(th -> ImgData.builder()
                            .imgName(th.getImgName())
                            .imgPath(th.getImgPath())
                            .build())
                    .toList();

            List<ImgData> deleteList = safeThumbnails.stream()
                    .filter(th -> !requestImgNames.contains(th.getImgName()))
                    .map(th -> ImgData.builder()
                            .imgName(th.getImgName())
                            .imgPath(th.getImgPath())
                            .build())
                    .toList();

            List<StoreThumbnail> deleteThumbnailList = safeThumbnails.stream()
                    .filter(th -> !requestImgNames.contains(th.getImgName()))
                    .toList();

            List<ImgData> imgDataList = imgStore.updateSubFileName(deleteList, keepList, imgs);
            imgStore.updateSubFilesDB(
                    safeThumbnails,
                    deleteThumbnailList,
                    imgDataList,
                    (existingThumbnail, newFileInfo) -> {
                        existingThumbnail.setImgName(newFileInfo.getImgName());
                        existingThumbnail.setImgPath(newFileInfo.getImgPath());

                        int orderIndex = request.getThumbnails().indexOf(newFileInfo.getImgName());
                        existingThumbnail.setImgOrder(orderIndex + 1);

                        return existingThumbnail;
                    },
                    thumbnailRepository
            );
        }

        syncList(
                request.getPaymentMethods(),
                paymentMethods,
                StorePaymentMethodDto::getPaymentMethodId,
                StorePaymentMethod::getId,
                StorePaymentMethod.class
        );

        syncList(
                request.getAmenities(),
                amenities,
                StoreAmenityDto::getAmenityId,
                StoreAmenity::getId,
                StoreAmenity.class
        );

        syncList(
                request.getDiscountEvents(),
                discountEvents,
                StoreDiscountEventDto::getDiscountEventId,
                StoreDiscountEvent::getId,
                StoreDiscountEvent.class
        );
    }

    private <D, E, ID> void syncList(
            List<D> requestDtoList,
            List<E> entityList,
            Function<D, ID> dtoIdExtractor,      // DTO에서 ID를 추출하는 함수
            Function<E, ID> entityIdExtractor,   // Entity에서 ID를 추출하는 함수
            Class<E> entityClass) {              // 새로 생성할 Entity의 클래스 타입

        if (requestDtoList != null) {

            Set<ID> requestedIds = requestDtoList.stream()
                    .map(dtoIdExtractor)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toSet());

            entityList.removeIf(entity -> {
                ID entityId = entityIdExtractor.apply(entity);
                return entityId != null && !requestedIds.contains(entityId);
            });

            requestDtoList.forEach(dto -> {
                ID dtoId = dtoIdExtractor.apply(dto);

                E existingEntity = entityList.stream()
                        .filter(entity -> {
                            ID entityId = entityIdExtractor.apply(entity);
                            return entityId != null && entityId.equals(dtoId);
                        })
                        .findFirst()
                        .orElse(null);

                if (existingEntity != null) {
                    modelMapper.map(dto, existingEntity);
                } else {
                    E newEntity = modelMapper.map(dto, entityClass);
                    entityList.add(newEntity);
                }
            });

        } else {
            entityList.clear();
        }
    }

    private Store checkAuthorization(Long storeId) {
        Identity identity = getIdentityInfo();

        if (!identity.getRole().equals(RoleType.ROLE_MANAGER))
            throw new UnauthorizedException("접근 권한이 없습니다.");

        Store store = storeRepository.findByManagerId(identity.getId())
                .orElseThrow(() -> new NotFoundException("등록된 가게가 없습니다."));

        if (!store.getId().equals(storeId))
            throw new UnauthorizedException("해당 가게에 대한 접근 권한이 없습니다.");

        return store;
    }
}
