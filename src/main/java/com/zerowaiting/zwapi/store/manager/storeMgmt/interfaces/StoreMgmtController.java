package com.zerowaiting.zwapi.store.manager.storeMgmt.interfaces;

import com.zerowaiting.zwapi.member.shared.dto.duplication.EmailRequest;
import com.zerowaiting.zwapi.member.shared.dto.duplication.Response;
import com.zerowaiting.zwapi.store.manager.storeMgmt.applications.StoreMgmtService;
import com.zerowaiting.zwapi.store.manager.storeMgmt.dto.AllInfoResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/store")
@RequiredArgsConstructor
public class StoreMgmtController {
    private final StoreMgmtService storeMgmtService;

    @GetMapping("/{storeId}/info")
    @ResponseStatus(HttpStatus.OK)
    public AllInfoResponse getStoreInfo(@RequestParam Long storeId) {
        return storeMgmtService.findStoreInfo(storeId);
    }
}
