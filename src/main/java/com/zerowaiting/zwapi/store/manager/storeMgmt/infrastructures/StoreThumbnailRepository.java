package com.zerowaiting.zwapi.store.manager.storeMgmt.infrastructures;

import com.zerowaiting.zwapi.store.manager.storeMgmt.domain.Store;
import com.zerowaiting.zwapi.store.manager.storeMgmt.domain.StoreThumbnail;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface StoreThumbnailRepository extends JpaRepository<StoreThumbnail, Long> {
    List<StoreThumbnail> findByStoreId(Long id);
    List<StoreThumbnail> findByStoreIdOrderByImgOrderAsc(Long storeId);
    Optional<StoreThumbnail> findFirstByStoreOrderByIdAsc(Store store);
}
