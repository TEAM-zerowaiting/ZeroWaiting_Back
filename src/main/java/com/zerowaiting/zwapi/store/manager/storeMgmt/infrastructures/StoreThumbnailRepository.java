package com.zerowaiting.zwapi.store.manager.storeMgmt.infrastructures;

import com.zerowaiting.zwapi.store.manager.storeMgmt.domain.StoreThumbnail;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface StoreThumbnailRepository extends JpaRepository<StoreThumbnail, Long> {
    List<StoreThumbnail> findByStoreId(Long id);
    List<StoreThumbnail> findByStoreIdOrderByImgOrderAsc(Long storeId);
}
