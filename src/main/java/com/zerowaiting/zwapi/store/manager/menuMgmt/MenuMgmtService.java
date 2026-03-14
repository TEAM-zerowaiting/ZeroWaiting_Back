package com.zerowaiting.zwapi.store.manager.menuMgmt;

import com.zerowaiting.zwapi.store.manager.menuMgmt.domain.Menu;
import com.zerowaiting.zwapi.store.manager.menuMgmt.dto.MenuEditorRequest;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class MenuMgmtService {
    private final MenuRepository menuRepository;

    //등록
    public Long registerMenu(Menu menu) {
        Menu savedMenu = menuRepository.save(menu);
        return savedMenu.getId();
    }

    //조회
    public List<MenuEditorRequest> getMenusByStoreId(Long storeId) {
        List<Menu> menus = menuRepository.findAllByStoreId(storeId);

        return menus.stream().map(MenuEditorRequest::toDTO).toList();
    }

    //삭제
    public void deleteMenu(Long menuId){
        //해당 메뉴가 존재하는지 확인 후 삭제
        if(!menuRepository.existsById(menuId)) {
            throw new IllegalArgumentException("해당 메뉴가 존재하지 않습니다.");
        }
        menuRepository.deleteById(menuId);
    }

    //수정
    public void updateMenu(Long menuId, MenuEditorRequest requestDto) {
        Menu menu = menuRepository.findById(menuId)
                .orElseThrow(()->new IllegalArgumentException("해당 메뉴가 없습니다. id =" + menuId));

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
}
