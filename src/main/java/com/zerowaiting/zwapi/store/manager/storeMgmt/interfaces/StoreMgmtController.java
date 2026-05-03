package com.zerowaiting.zwapi.store.manager.storeMgmt.interfaces;

import com.zerowaiting.zwapi.member.manager.dto.SignUpRequest;
import com.zerowaiting.zwapi.member.shared.dto.duplication.EmailRequest;
import com.zerowaiting.zwapi.member.shared.dto.duplication.Response;
import com.zerowaiting.zwapi.store.manager.storeMgmt.applications.StoreMgmtService;
import com.zerowaiting.zwapi.store.manager.storeMgmt.dto.AllInfoResponse;
import com.zerowaiting.zwapi.store.manager.storeMgmt.dto.EditInfoRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/store")
@RequiredArgsConstructor
public class StoreMgmtController {
    private final StoreMgmtService storeMgmtService;

    @GetMapping("/{storeId}/info")
    @ResponseStatus(HttpStatus.OK)
    public AllInfoResponse getStoreInfo(@PathVariable Long storeId) {
        return storeMgmtService.findStoreInfo(storeId);
    }

    @PutMapping("/info")
    @ResponseStatus(HttpStatus.OK)
    public void updateStoreInfo(
            @RequestPart(value = "thumbnailImg", required = false) List<MultipartFile> imgs,
            @Valid @RequestPart("shopInfoDto") EditInfoRequest request
    ) {
        storeMgmtService.updateStoreInfo(imgs, request);
    }

    @PatchMapping("/{storeId}/early-close")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void closeEarly(@PathVariable Long storeId) {
        storeMgmtService.closeStore(storeId);
    }

    @PatchMapping("/{storeId}/open")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void openStore(@PathVariable Long storeId) {
        storeMgmtService.openStore(storeId);
    }
}
