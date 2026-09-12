package com.zerowaiting.zwapi.store.user.search;

import com.zerowaiting.zwapi.store.manager.storeMgmt.domain.Store;
import com.zerowaiting.zwapi.store.user.search.dto.RequirementsRequest;

import java.util.List;

public interface SearchStoreRepositoryCustom {
    List<Store> findStoresByDynamicQuery(RequirementsRequest request, List<Long> nearbyStoreIds);
}
