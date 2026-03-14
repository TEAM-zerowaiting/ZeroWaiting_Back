package com.zerowaiting.zwapi.store.manager.menuMgmt;

import com.zerowaiting.zwapi.store.manager.menuMgmt.domain.Menu;
import com.zerowaiting.zwapi.store.manager.menuMgmt.dto.MenuAdderRequest;
import com.zerowaiting.zwapi.store.manager.menuMgmt.dto.MenuEditorRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/store/{storeId}/menu")
public class MenuMgmtController {
    private final MenuMgmtService menuMgmtService;

    @PostMapping
    public ResponseEntity<Long> createMenu(@PathVariable Long storeId, @RequestBody MenuAdderRequest requestDto) {
        Menu menu = Menu.builder()
                .storeId(storeId)
                .dishCategory(requestDto.getDishCategory())
                .classification(requestDto.getClassification())
                .name(requestDto.getName())
                .price(requestDto.getPrice())
                .imgName(requestDto.getImgName())
                .imgPath(requestDto.getImgPath())
                .signatureDish(requestDto.isSignatureDish())
                .recommendedDish(requestDto.isRecommendedDish())
                .timeAttack(requestDto.isTimeAttack())
                .discountPercent(requestDto.getDiscountPercent())
                .timeLimit(requestDto.getTimeLimit())
                .build();

        return ResponseEntity.ok(menuMgmtService.registerMenu(menu));
    }

    @GetMapping
    public ResponseEntity<List<MenuEditorRequest>> getMenus(@PathVariable Long storeId) {
        List<MenuEditorRequest> menus = menuMgmtService.getMenusByStoreId(storeId);
        return ResponseEntity.ok(menus);
    }

    @DeleteMapping("/{menuId}")
    public ResponseEntity<Void> deleteMenu(@PathVariable Long storeId, @PathVariable Long menuId) {
        menuMgmtService.deleteMenu(menuId);
        return ResponseEntity.ok().build();
    }

    @PatchMapping("/{menuId}")
    public ResponseEntity<Void> updateMenu(
            @PathVariable Long storeId,
            @PathVariable Long menuId,
            @RequestBody MenuEditorRequest requestDto) {

        menuMgmtService.updateMenu(menuId, requestDto);
        return ResponseEntity.ok().build();
    }
}
