package com.zerowaiting.zwapi.store.manager.menuMgmt;

import com.zerowaiting.zwapi.member.manager.dto.SignUpRequest;
import com.zerowaiting.zwapi.store.manager.menuMgmt.dto.MenuAdderRequest;
import com.zerowaiting.zwapi.store.manager.menuMgmt.dto.MenuEditorRequest;
import com.zerowaiting.zwapi.store.shared.menu.domain.Menu;
import com.zerowaiting.zwapi.store.shared.menu.dto.MenuDto;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.net.http.HttpResponse;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/store/{storeId}/menu")
public class MenuMgmtController {
    private final MenuMgmtService menuMgmtService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Long createMenu(
            @PathVariable Long storeId,
            @RequestPart("menuImg") MultipartFile img,
            @Valid @RequestPart("MenuAdderRequest") MenuAdderRequest menuAdderRequest) {
        return menuMgmtService.registerMenu(storeId, img, menuAdderRequest);
    }

    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public Map<String,List<MenuDto>> getMenus(@PathVariable Long storeId) {
        List<MenuDto> menuList = menuMgmtService.getMenuListByStoreId(storeId);

        Map<String, List<MenuDto>> response = new HashMap<>();
        response.put("menuList", menuList);
        return response;
    }

    @DeleteMapping("/{menuId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteMenu(@PathVariable Long menuId) {
        menuMgmtService.deleteMenu(menuId);
    }

    @PatchMapping("/{menuId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void updateMenu(
            @PathVariable Long menuId,
            @RequestPart("menuImg") MultipartFile img,
            @Valid @RequestPart MenuEditorRequest requestDto) {
        menuMgmtService.updateMenu(menuId, img, requestDto);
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
