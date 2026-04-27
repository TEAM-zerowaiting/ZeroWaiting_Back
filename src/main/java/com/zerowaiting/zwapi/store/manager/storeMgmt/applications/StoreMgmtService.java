package com.zerowaiting.zwapi.store.manager.storeMgmt.applications;

import com.zerowaiting.zwapi.global.enums.RoleType;
import com.zerowaiting.zwapi.global.enums.StoreCategoryEnum;
import com.zerowaiting.zwapi.global.enums.StoreSubCategoryEnum;
import com.zerowaiting.zwapi.global.exception.NotFoundException;
import com.zerowaiting.zwapi.global.exception.UnauthorizedException;
import com.zerowaiting.zwapi.global.util.identity.Identity;
import com.zerowaiting.zwapi.global.util.img.ImgData;
import com.zerowaiting.zwapi.global.util.img.ImgStore;
import com.zerowaiting.zwapi.store.manager.storeMgmt.domain.*;
import com.zerowaiting.zwapi.store.manager.storeMgmt.dto.*;
import com.zerowaiting.zwapi.store.manager.storeMgmt.infrastructures.*;
import com.zerowaiting.zwapi.store.manager.utils.StoreFinder;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.*;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Collectors;

import static com.zerowaiting.zwapi.global.util.identity.CheckRole.checkManager;
import static com.zerowaiting.zwapi.global.util.identity.IdentityGetterUtil.getIdentityInfo;

@Service
@RequiredArgsConstructor
public class StoreMgmtService {
    private final MongoTemplate mongoTemplate;
    private final StoreSubCategoryRepository subCategoryRepository;
    private final StoreThumbnailRepository thumbnailRepository;
    private final StorePaymentMethodRepository paymentMethodRepository;
    private final StoreAmenityRepository amenityRepository;
    private final StoreEventRepository eventRepository;
    private final ModelMapper modelMapper;
    private final ImgStore imgStore;
    private final StoreFinder storeFinder;

    public void createStoreLocation(Long storeId, double longitude, double latitude) {
        StoreLocation storeLocation = new StoreLocation(storeId, longitude, latitude);
        mongoTemplate.insert(storeLocation);
    }

    public AllInfoResponse findStoreInfo(Long storeId) {
        Store store = storeFinder.checkAuthAndGetStore(storeId);

        List<StoreSubCategory> subCategoryList = subCategoryRepository.findByStoreId(storeId);
        List<StoreThumbnail> thumbnails = thumbnailRepository.findByStoreId(storeId);
        List<StorePaymentMethod> paymentMethods = paymentMethodRepository.findByStoreId(storeId);
        List<StoreAmenity> amenities = amenityRepository.findByStoreId(storeId);
        List<StoreDiscountEvent> discountEvents = eventRepository.findByStoreId(storeId);

        return AllInfoResponse.builder()
                .storeMgmtInfoDto(modelMapper.map(store, StoreMgmtInfoDto.class))
                .subCategoryList(subCategoryList.stream()
                        .map(s -> modelMapper.map(s, StoreSubCategoryDto.class)).toList())
                .thumbnails(thumbnails.stream()
                        .map(t -> modelMapper.map(t, StoreThumbnailDto.class)).toList())
                .paymentMethods(paymentMethods.stream()
                        .map(p -> modelMapper.map(p, StorePaymentMethodDto.class)).toList())
                .amenities(amenities.stream()
                        .map(a -> modelMapper.map(a, StoreAmenityDto.class)).toList())
                .discountEvents(discountEvents.stream()
                        .map(d -> modelMapper.map(d, StoreDiscountEventDto.class)).toList())
                .build();
    }

    @Transactional
    public void updateStoreInfo(List<MultipartFile> imgs, EditInfoRequest request) {
        Store store = storeFinder.checkAuthAndGetStore(request.getStoreMgmtInfoDto().getStoreId());

        validateCategory(request.getStoreMgmtInfoDto().getMainCategory(), request.getStoreMgmtInfoDto().getSubCategoryList());

        StoreMgmtInfoDto dto = request.getStoreMgmtInfoDto();
        store.setAddressDetail(dto.getAddressDetail());
        store.setIntro(dto.getIntro());
        store.setExplanation(dto.getExplanation());
        store.setPhoneNumber(dto.getPhoneNumber());
        store.setMainCategory(dto.getMainCategory());
        store.setNote(dto.getNote());
        store.setCloseDate(dto.getCloseDate());
        store.setIsActive(dto.getIsActive());

        List<StoreSubCategory> subCategoryList = subCategoryRepository.findByStoreId(store.getId());
        List<StoreThumbnail> thumbnails = thumbnailRepository.findByStoreId(store.getId());
        List<StorePaymentMethod> paymentMethods = paymentMethodRepository.findByStoreId(store.getId());
        List<StoreAmenity> amenities = amenityRepository.findByStoreId(store.getId());
        List<StoreDiscountEvent> discountEvents = eventRepository.findByStoreId(store.getId());

        List<StoreThumbnail> safeThumbnails = (!thumbnails.isEmpty()) ? thumbnails : new ArrayList<>();

        if (imgs == null || imgs.isEmpty()) {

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
            if(safeThumbnails.isEmpty()) {
                System.out.println("imgs.getFirst().getName(): 1   " + imgs.getFirst().getOriginalFilename());
                List<ImgData> imgDataList = imgStore.getStorageSubFileName(imgs, ImgStore.THUMBNAILS);

                List<StoreThumbnail> savingThumbnails = imgDataList.stream()
                        .map(imgData ->
                                    StoreThumbnail.builder()
                                            .store(store)
                                            .imgName(imgData.getImgName())
                                            .imgPath(imgData.getImgPath())
                                            .imgOrder(imgDataList.indexOf(imgData))
                                            .build())
                        .toList();

                thumbnailRepository.saveAll(savingThumbnails);
            } else {
                System.out.println("imgs.getFirst().getName(): 2   " + imgs.getFirst().getOriginalFilename());
                List<String> imgsString = imgs.stream().map(
                        MultipartFile::getOriginalFilename
                ).toList();
                Set<String> requestImgNames = new HashSet<>(imgsString);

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
                System.out.println("keepList:  " + keepList);
                System.out.println("deleteList:  " + deleteList);
                System.out.println("deleteThumbnailList:  " + deleteThumbnailList);

                List<ImgData> imgDataList = imgStore.updateSubFileName(deleteList, keepList, imgs);
                System.out.println("imgDataList:  " + imgDataList);
                imgStore.updateSubFilesDB(
                        safeThumbnails,
                        deleteThumbnailList,
                        imgDataList,
                        (existingThumbnail, newFileInfo) -> {
                            existingThumbnail.setImgName(newFileInfo.getImgName());
                            existingThumbnail.setImgPath(newFileInfo.getImgPath());

                            int orderIndex = imgsString.indexOf(newFileInfo.getImgName());
                            existingThumbnail.setImgOrder(orderIndex);

                            return existingThumbnail;
                        },
                        thumbnailRepository
                );
            }
        }

        syncWithRepository(
                subCategoryRepository,
                request.getStoreMgmtInfoDto().getSubCategoryList(),
                subCategoryList,
                StoreSubCategoryDto::getSubCategoryId,
                StoreSubCategory::getId,
                StoreSubCategory.class,
                entity -> entity.setStore(store),
                (requestDto, existing) -> existing.setSubCategory(requestDto.getSubCategory())
        );

        syncWithRepository(
                paymentMethodRepository,
                request.getPaymentMethods(),
                paymentMethods,
                StorePaymentMethodDto::getPaymentMethodId,
                StorePaymentMethod::getId,
                StorePaymentMethod.class,
                entity -> entity.setStore(store),
                (requestDto, existing) -> existing.setPaymentMethod(requestDto.getPaymentMethod())

        );

        syncWithRepository(
                amenityRepository,
                request.getAmenities(),
                amenities,
                StoreAmenityDto::getAmenityId,
                StoreAmenity::getId,
                StoreAmenity.class,
                entity -> entity.setStore(store),
                (requestDto, existing) -> existing.setAmenity(requestDto.getAmenity())
        );

        syncWithRepository(
                eventRepository,
                request.getDiscountEvents(),
                discountEvents,
                StoreDiscountEventDto::getDiscountEventId,
                StoreDiscountEvent::getId,
                StoreDiscountEvent.class,
                entity -> entity.setStore(store),
                (requestDto, existing) -> {
                    existing.setTitle(requestDto.getTitle());
                    existing.setText(requestDto.getText());
                });
    }

    private <D, E, ID> void syncWithRepository(
            JpaRepository<E, ID> repository, // DB 조작을 위해 Repository를 직접 받음
            List<D> dtoList,                 // 클라이언트가 보낸 요청 DTO 리스트
            List<E> entityList,              // DB에서 꺼내온 기존 엔티티 리스트
            Function<D, ID> dtoIdExtractor,
            Function<E, ID> entityIdExtractor,
            Class<E> entityClass,
            Consumer<E> fkSetter,
            BiConsumer<D, E> updater) {

        boolean isDtoEmpty = (dtoList == null || dtoList.isEmpty());
        boolean isEntityEmpty = (entityList == null || entityList.isEmpty());

        // 1. 기존 0 && 요청 0 -> 아무 일도 하지 않음
        if (isEntityEmpty && isDtoEmpty) {
            return;
        }

        // 2. 기존 N && 요청 0 -> 모두 삭제
        if (!isEntityEmpty && isDtoEmpty) {
            repository.deleteAll(entityList);
            return;
        }

        // 3. 기존 0 && 요청 N -> 모두 삽입 (새로운 등록)
        if (isEntityEmpty && !isDtoEmpty) {
            List<E> newEntities = dtoList.stream().map(dto -> {
                E newEntity = modelMapper.map(dto, entityClass);
                fkSetter.accept(newEntity); // 부모(Store) FK 세팅
                return newEntity;
            }).collect(Collectors.toList());

            repository.saveAll(newEntities);
            return;
        }

        // 4. 기존 N && 요청 M -> 분기 처리 (수정, 삭제, 추가)
        // DTO에서 유효한 ID(null 제외)를 가진 항목들을 Map으로 추출 (빠른 검색용)
        Map<ID, D> dtoMap = dtoList.stream()
                .filter(dto -> dtoIdExtractor.apply(dto) != null)
                .collect(Collectors.toMap(dtoIdExtractor, dto -> dto));

        List<E> toDelete = new ArrayList<>();
        List<E> toSave = new ArrayList<>();

        // 기존 엔티티를 순회하며 '수정할 것'과 '삭제할 것' 분류
        for (E entity : entityList) {
            ID entityId = entityIdExtractor.apply(entity);
            if (dtoMap.containsKey(entityId)) {
                // ID가 같으면 수정 (Update)
                updater.accept(dtoMap.get(entityId), entity);
                toSave.add(entity);
            } else {
                // DB엔 있는데 DTO엔 없으면 삭제 (Delete)
                toDelete.add(entity);
            }
        }

        // DTO 중 ID가 null인 것은 '새로운 삽입'으로 분류
        for (D dto : dtoList) {
            if (dtoIdExtractor.apply(dto) == null) {
                E newEntity = modelMapper.map(dto, entityClass);
                fkSetter.accept(newEntity);
                toSave.add(newEntity);
            }
        }

        // 분류된 결과에 따라 명시적으로 DB 쿼리(Repository) 실행
        if (!toDelete.isEmpty()) {
            repository.deleteAll(toDelete);
        }
        if (!toSave.isEmpty()) {
            repository.saveAll(toSave);
        }
    }

    public void validateCategory(StoreCategoryEnum main, List<StoreSubCategoryDto> subList) {
        for (StoreSubCategoryDto sub : subList) {
            if (sub.getSubCategory().getMainCategory() != main) {
                throw new IllegalArgumentException("해당 메인 카테고리에 속하지 않는 서브 카테고리입니다.");
            }
        }
    }

    public void closeStore(Long storeId) {
        Store store = storeFinder.checkAuthAndGetStore(storeId);
        store.setIsActive(false);
    }

    public void openStore(Long storeId) {
        Store store = storeFinder.checkAuthAndGetStore(storeId);
        store.setIsActive(true);
    }
}
