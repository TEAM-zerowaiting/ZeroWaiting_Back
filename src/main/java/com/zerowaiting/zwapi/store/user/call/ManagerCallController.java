package com.zerowaiting.zwapi.store.user.call;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
public class ManagerCallController {
    private final ManagerCallService managerCallService;

    @PostMapping("/api/store/{storeId}/manager-call")
    @ResponseStatus(HttpStatus.CREATED)
    public void callManager(@PathVariable Long storeId,
                            @RequestBody ManagerCallRequest request) {

        managerCallService.callManager(storeId, request);
    }
}
