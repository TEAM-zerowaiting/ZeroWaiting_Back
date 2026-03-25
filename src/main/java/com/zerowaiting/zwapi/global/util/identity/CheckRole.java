package com.zerowaiting.zwapi.global.util.identity;

import com.zerowaiting.zwapi.global.enums.RoleType;
import com.zerowaiting.zwapi.global.exception.NotFoundException;
import com.zerowaiting.zwapi.global.exception.UnauthorizedException;
import com.zerowaiting.zwapi.store.manager.storeMgmt.domain.Store;
import com.zerowaiting.zwapi.store.manager.storeMgmt.infrastructures.StoreRepository;
import com.zerowaiting.zwapi.store.manager.utils.StoreFinder;
import lombok.RequiredArgsConstructor;

import static com.zerowaiting.zwapi.global.util.identity.IdentityGetterUtil.getIdentityInfo;

@RequiredArgsConstructor
public class CheckRole {
    public static void checkAdmin() {
        Identity identity = getIdentityInfo();

        if (!identity.getRole().equals(RoleType.ROLE_ADMIN))
            throw new UnauthorizedException("권한이 없습니다.");
    }

    public static void checkManager() {
        Identity identity = getIdentityInfo();

        if (!identity.getRole().equals(RoleType.ROLE_MANAGER))
            throw new UnauthorizedException("권한이 없습니다.");
    }

    public static void checkUser() {
        Identity identity = getIdentityInfo();

        if (!identity.getRole().equals(RoleType.ROLE_USER))
            throw new UnauthorizedException("권한이 없습니다.");
    }
}
