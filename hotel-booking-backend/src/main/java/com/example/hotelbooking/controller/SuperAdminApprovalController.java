package com.example.hotelbooking.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.example.hotelbooking.dto.superadmin.PendingAdminDto;
import com.example.hotelbooking.service.AdminApprovalService;

@RestController
@RequestMapping("/api/super/admin-approvals")
public class SuperAdminApprovalController {

    private final AdminApprovalService adminApprovalService;

    public SuperAdminApprovalController(AdminApprovalService adminApprovalService) {
        this.adminApprovalService = adminApprovalService;
    }

    @GetMapping
    public List<PendingAdminDto> listPendingAdmins() {
        return adminApprovalService.listPendingAdmins();
    }

    @PostMapping("/{adminId}/approve")
    public PendingAdminDto approve(@PathVariable Long adminId) {
        return adminApprovalService.approveAdmin(adminId);
    }

    @PostMapping("/{adminId}/reject")
    @ResponseStatus(HttpStatus.OK)
    public PendingAdminDto reject(@PathVariable Long adminId) {
        return adminApprovalService.rejectAdmin(adminId);
    }
}
