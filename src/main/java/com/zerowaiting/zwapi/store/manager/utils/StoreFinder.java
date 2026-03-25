package com.zerowaiting.zwapi.store.manager.utils;

import com.zerowaiting.zwapi.global.exception.NotFoundException;
import com.zerowaiting.zwapi.global.exception.UnauthorizedException;
import com.zerowaiting.zwapi.global.util.identity.Identity;
import com.zerowaiting.zwapi.store.manager.storeMgmt.domain.Store;
import com.zerowaiting.zwapi.store.manager.storeMgmt.infrastructures.StoreRepository;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import static com.zerowaiting.zwapi.global.util.identity.CheckRole.checkManager;
import static com.zerowaiting.zwapi.global.util.identity.IdentityGetterUtil.getIdentityInfo;

@Component
@RequiredArgsConstructor
public class StoreFinder {
    private final StoreRepository storeRepository;

    public Store getStoreByManagerId() {
        Identity identity = getIdentityInfo();
        return storeRepository.findByManagerId(identity.getId())
                .orElseThrow(() -> new NotFoundException("생성된 매장이 없습니다."));
    }

    public void checkAuthorizationByStoreId(Long storeId) {
        if (!getStoreByManagerId().getId().equals(storeId))
            throw new UnauthorizedException("해당 가게 관리에 대한 권한이 없습니다.");
    }

    public Store checkAuthAndGetStore(Long storeId) {
        checkManager();
        checkAuthorizationByStoreId(storeId);
        return getStoreByManagerId();
    }
}
