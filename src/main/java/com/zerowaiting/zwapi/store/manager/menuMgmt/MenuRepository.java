package com.zerowaiting.zwapi.store.manager.menuMgmt;

import com.zerowaiting.zwapi.store.shared.menu.domain.Menu;
import org.springframework.data.jpa.repository.JpaRepository;
import com.zerowaiting.zwapi.store.shared.menu.dto.MenuDto;

import java.util.List;

public interface MenuRepository extends JpaRepository<Menu, Long> {
    List<Menu> findAllByStoreId(Long storeId);
}
