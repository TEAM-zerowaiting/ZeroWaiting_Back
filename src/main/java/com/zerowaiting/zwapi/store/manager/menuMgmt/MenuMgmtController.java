package com.zerowaiting.zwapi.store.manager.menuMgmt;

import com.zerowaiting.zwapi.store.manager.menuMgmt.dto.MenuAdderRequest;
import com.zerowaiting.zwapi.store.manager.menuMgmt.dto.MenuEditorRequest;
import com.zerowaiting.zwapi.store.shared.menu.dto.MenuDto;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/store")
public class MenuMgmtController {
    private final MenuMgmtService menuMgmtService;

    @PostMapping("/{storeId}/menu")
    @ResponseStatus(HttpStatus.CREATED)
    public Long createMenu(
            @PathVariable Long storeId,
            @RequestPart(value = "menuImg") MultipartFile img,
            @Valid @RequestPart("menuDto") MenuAdderRequest menuAdderRequest) {
        return menuMgmtService.registerMenu(storeId, img, menuAdderRequest);
    }

    @GetMapping("/{storeId}/menus")
    @ResponseStatus(HttpStatus.OK)
    public List<MenuDto> getMenus(@PathVariable Long storeId) {
        return menuMgmtService.getMenuListByStoreId(storeId);
    }

    @DeleteMapping("/menu/{menuId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteMenu(@PathVariable Long menuId) {
        menuMgmtService.deleteMenu(menuId);
    }

    @PatchMapping("/menu")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void updateMenu(
            @RequestPart(value = "menuImg", required = false) MultipartFile img,
            @Valid @RequestPart("menuDto") MenuEditorRequest requestDto) {
        menuMgmtService.updateMenu(img, requestDto);
    }

    // 만약 서비스에서 메뉴 불러오기 실패 시 IllegalStateException
    @ExceptionHandler(IllegalStateException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, String> handleIllegalStateException(IllegalStateException e) {
        Map<String, String> errorResponse = new HashMap<>();
        errorResponse.put("error", e.getMessage());
        return errorResponse;
    }
}
