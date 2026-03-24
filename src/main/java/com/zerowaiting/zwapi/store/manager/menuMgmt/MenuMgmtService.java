package com.zerowaiting.zwapi.store.manager.menuMgmt;


import com.zerowaiting.zwapi.global.enums.RoleType;
import com.zerowaiting.zwapi.global.exception.NotFoundException;
import com.zerowaiting.zwapi.global.exception.UnauthorizedException;
import com.zerowaiting.zwapi.global.util.identity.Identity;
import com.zerowaiting.zwapi.global.util.img.ImgData;
import com.zerowaiting.zwapi.global.util.img.ImgStore;
import com.zerowaiting.zwapi.store.manager.menuMgmt.dto.MenuAdderRequest;
import com.zerowaiting.zwapi.store.manager.menuMgmt.dto.MenuEditorRequest;
import com.zerowaiting.zwapi.store.manager.storeMgmt.domain.Store;
import com.zerowaiting.zwapi.store.manager.storeMgmt.infrastructures.StoreRepository;
import com.zerowaiting.zwapi.store.shared.menu.domain.Menu;
import com.zerowaiting.zwapi.store.shared.menu.dto.MenuDto;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

import static com.zerowaiting.zwapi.global.util.identity.IdentityGetterUtil.getIdentityInfo;

@Service
@RequiredArgsConstructor
@Transactional
public class MenuMgmtService {
    private final MenuRepository menuRepository;
    private final StoreRepository storeRepository;
    private ModelMapper modelMapper;
    private ImgStore imgStore;

    @Transactional
    public Long registerMenu(Long storeId, MultipartFile img, MenuAdderRequest menuAdderRequest) {
        checkAuthorizationByStoreId(storeId);

        ImgData imgInfo = imgStore.getStorageMainImgName(img);

        Menu menu = modelMapper.map(menuAdderRequest, Menu.class);
        menu.setImgName(imgInfo.getImgName());
        menu.setImgPath(imgInfo.getImgPath());

        Menu savedMenu = menuRepository.save(menu);
        return savedMenu.getId();
    }

    //조회
    public List<MenuDto> getMenuListByStoreId(Long storeId) {
        checkAuthorizationByStoreId(storeId);

        List<Menu> menuList = menuRepository.findAllByStoreId(storeId);

        return menuList.stream().map(
                menu -> modelMapper.map(menu, MenuDto.class)
        ).toList();
    }

    //삭제
    @Transactional
    public void deleteMenu(Long menuId){
        menuRepository.delete(checkAuthorizationByMenuId(menuId));
    }

    //수정
    @Transactional
    public void updateMenu(Long menuId, MultipartFile img, MenuEditorRequest dto) {
        Menu menu = checkAuthorizationByMenuId(menuId);
        ImgData imgInfo = imgStore.updateMainImgName(menu, img);

        menu.setDishCategory(dto.getDishCategory());
        menu.setClassification(dto.getClassification());
        menu.setName(dto.getName());
        menu.setPrice(dto.getPrice());
        menu.setImgName(imgInfo.getImgName());
        menu.setImgPath(imgInfo.getImgPath());
        menu.setSignatureDish(dto.isSignatureDish());
        menu.setRecommendedDish(dto.isRecommendedDish());
        menu.setTimeAttack(dto.isTimeAttack());
        menu.setDiscountPercent(dto.getDiscountPercent());
        menu.setTimeLimit(dto.getTimeLimit());
    }

    private Menu checkAuthorizationByMenuId(Long menuId) {
        Store store = checkRole();

        Menu menu = menuRepository.findById(menuId)
                .orElseThrow(() -> new NotFoundException("메뉴가 존재하지 않습니다."));

        if (!store.equals(menu.getStore()))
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
