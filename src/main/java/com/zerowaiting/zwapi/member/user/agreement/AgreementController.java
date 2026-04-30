package com.zerowaiting.zwapi.member.user.agreement;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/agreement/")
@RequiredArgsConstructor
public class AgreementController {
    private final AgreementService agreementService;

    @PostMapping("/location/user")
    public void updateLocationAgreement(@RequestBody LocationAgreementRequest request) {
        agreementService.updateUserLocationAgreementStatus(request.isStatus());
    }
}
