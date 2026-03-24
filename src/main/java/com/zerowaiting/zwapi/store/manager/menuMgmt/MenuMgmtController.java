package com.zerowaiting.zwapi.store.manager.menuMgmt;

import com.zerowaiting.zwapi.member.manager.dto.SignUpRequest;
import com.zerowaiting.zwapi.store.manager.menuMgmt.dto.MenuAdderRequest;
import com.zerowaiting.zwapi.store.manager.menuMgmt.dto.MenuEditorRequest;
import com.zerowaiting.zwapi.store.shared.menu.dto.MenuDto;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.net.http.HttpResponse;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/store/{storeId}/menu")
public class MenuMgmtController {
    private final MenuMgmtService menuMgmtService;

//    @RequestPart("img")
//    MultipartFile img,
//    @Valid
//    @RequestPart("request")
//    SignUpRequest request) {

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
    public List<MenuDto> getMenus(@PathVariable Long storeId) {
        return menuMgmtService.getMenuListByStoreId(storeId);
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
}
