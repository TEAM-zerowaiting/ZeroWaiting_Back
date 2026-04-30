package com.zerowaiting.zwapi.store.manager.storeMgmt.infrastructures;

import com.zerowaiting.zwapi.store.manager.storeMgmt.domain.Store;
import com.zerowaiting.zwapi.store.user.search.dto.RequirementsRequest;

import java.util.List;

public interface StoreRepositoryCustom {
    List<Store> findStoresByDynamicQuery(RequirementsRequest request, Long prev);
    List<Store> findNearbyStores(List<Long> storeIds);
}
