package com.zerowaiting.zwapi.store.manager.menuMgmt;


import com.zerowaiting.zwapi.global.enums.RoleType;
import com.zerowaiting.zwapi.global.exception.NotFoundException;
import com.zerowaiting.zwapi.global.exception.UnauthorizedException;
import com.zerowaiting.zwapi.global.util.identity.Identity;
import com.zerowaiting.zwapi.store.manager.menuMgmt.dto.MenuAdderRequest;
import com.zerowaiting.zwapi.store.manager.menuMgmt.dto.MenuEditorRequest;
import com.zerowaiting.zwapi.store.manager.storeMgmt.domain.Store;
import com.zerowaiting.zwapi.store.manager.storeMgmt.infrastructures.StoreRepository;
import com.zerowaiting.zwapi.store.shared.menu.dto.Menu;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

import static com.zerowaiting.zwapi.global.util.identity.IdentityGetterUtil.getIdentityInfo;

@Service
@RequiredArgsConstructor
@Transactional
public class MenuMgmtService {
    private final MenuRepository menuRepository;
    private final StoreRepository storeRepository;

    public Long registerMenu(Long storeId, MenuAdderRequest menuAdderRequest) {
        checkAuthorizationByStoreId(storeId);

        Menu menu = menuAdderRequest.toEntity(storeId);

        Menu savedMenu = menuRepository.save(menu);
        return savedMenu.getId();
    }

    //조회
    public List<MenuEditorRequest> getMenusByStoreId(Long storeId) {
        checkAuthorizationByStoreId(storeId);

        List<Menu> menus = menuRepository.findAllByStoreId(storeId);

        return menus.stream().map(MenuEditorRequest::toDTO).toList();
    }

    //삭제
    public void deleteMenu(Long menuId){
        menuRepository.delete(checkAuthorizationByMenuId(menuId));
    }

    //수정
    public void updateMenu(Long menuId, MenuEditorRequest requestDto) {
        Menu menu = checkAuthorizationByMenuId(menuId);
        menu.update(
                requestDto.getDishCategory(),
                requestDto.getClassification(),
                requestDto.getName(),
                requestDto.getPrice(),
                requestDto.getImgName(),
                requestDto.getImgPath(),
                requestDto.isSignatureDish(),
                requestDto.isRecommendedDish(),
                requestDto.isTimeAttack(),
                requestDto.getDiscountPercent(),
                requestDto.getTimeLimit()
        );
    }

    private Menu checkAuthorizationByMenuId(Long menuId) {
        Store store = checkRole();

        Menu menu = menuRepository.findById(menuId)
                .orElseThrow(() -> new NotFoundException("메뉴가 존재하지 않습니다."));

        if (!store.getId().equals(menu.getStoreId()))
            throw new UnauthorizedException("해당 가게 관리에 대한 권한이 없습니다.");

        return menu;
    }

    private void checkAuthorizationByStoreId(Long storeId) {
        Store store = checkRole();

        if (!store.getId().equals(storeId))
            throw new UnauthorizedException("해당 가게 관리에 대한 권한이 없습니다.");
    }

    private Store checkRole() {
        Identity identity = getIdentityInfo();

        if (!identity.getRole().equals(RoleType.ROLE_MANAGER))
            throw new UnauthorizedException("권한이 없습니다.");

        return storeRepository.findByManagerId(identity.getId())
                .orElseThrow(() -> new NotFoundException("등록된 가게가 없습니다."));
    }
}
