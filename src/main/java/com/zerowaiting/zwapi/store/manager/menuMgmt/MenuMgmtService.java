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
}
