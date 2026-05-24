package com.zerowaiting.zwapi.member.admin;

import com.zerowaiting.zwapi.member.admin.dto.ManagerApproveRequest;
import com.zerowaiting.zwapi.member.admin.dto.ManagerListResponse;
import com.zerowaiting.zwapi.member.admin.dto.ManagerRejectRequest;
import com.zerowaiting.zwapi.member.shared.dto.sign.SignInRequest;
import com.zerowaiting.zwapi.member.shared.dto.sign.SignInResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {
    private final AdminService adminService;

    @PostMapping("/auth")
    @ResponseStatus(HttpStatus.OK)
    public SignInResponse adminSignIn(@RequestBody SignInRequest request) {
        return adminService.getAdminToken(request);
    }

    @GetMapping("/managers/list")
    @ResponseStatus(HttpStatus.OK)
    public ManagerListResponse getPendingManagerList() {
        return adminService.getPendingList();
    }

    @PatchMapping("/manager/approvement/first-time")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public void updateManagerApproveFirstTime(@RequestBody ManagerApproveRequest request) {
        adminService.changeApprovementFirstTime(request);
    }

    @PatchMapping("/manager/approvement")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public void updateManagerApprove(@RequestBody ManagerApproveRequest request) {
        adminService.changeApprovement(request);
    }

    @PatchMapping("/manager/rejection")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public void updateManagerReject(@RequestBody ManagerRejectRequest request) {
        adminService.changeRejecting(request);
    }

    @PostMapping("/batch/timeslot/run")
    @ResponseStatus(HttpStatus.OK)
    public void makeTimeslot(@RequestBody LocalDate date) {
        adminService.makeTimeslot(date);
    }
}
