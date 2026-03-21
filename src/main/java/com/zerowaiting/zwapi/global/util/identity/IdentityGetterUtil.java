package com.zerowaiting.zwapi.global.util.identity;

import com.zerowaiting.zwapi.global.enums.RoleType;
import com.zerowaiting.zwapi.global.exception.UnauthorizedException;
import com.zerowaiting.zwapi.global.security.CustomUserDetails;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Objects;


public class IdentityGetterUtil {
    public static Identity getIdentityInfo() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        Object principal = Objects.requireNonNull(auth).getPrincipal();

        long id = -1;
        if (principal instanceof CustomUserDetails userDetails) {
            String strId = userDetails.getUsername();
            id = Long.parseLong(strId);
        }

        String roleCode = auth.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .findFirst()
                .orElse("");

        if ("ROLE_ANONYMOUS".equals(roleCode)) {
            throw new UnauthorizedException("로그인이 필요합니다.");
        }

        return Identity.builder().id(id).role(RoleType.valueOf(roleCode)).build();
    }
}
