
package com.vericred.controller;

import com.vericred.dto.HRCompanyResponse;
import com.vericred.service.HRAdminService;
import com.vericred.service.HRApprovalService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/hr")
@PreAuthorize("hasRole('SUPER_ADMIN')")
public class HRApprovalController {

    private final HRApprovalService hrApprovalService;
    private final HRAdminService hrAdminService;

    public HRApprovalController(
            HRApprovalService hrApprovalService,
            HRAdminService hrAdminService) {
        this.hrApprovalService = hrApprovalService;
        this.hrAdminService = hrAdminService;
    }

    @GetMapping("/pending")
    public ResponseEntity<List<HRCompanyResponse>> getPendingHRCompanies() {
        return ResponseEntity.ok(
                hrAdminService.getPendingHRCompanies()
        );
    }

    @PatchMapping("/{companyId}/approve")
    public ResponseEntity<Map<String, String>> approveHR(
            @PathVariable Long companyId) {
        return ResponseEntity.ok(Map.of(
                "message", hrApprovalService.approveHR(companyId)
        ));
    }

    @PatchMapping("/{companyId}/reject")
    public ResponseEntity<Map<String, String>> rejectHR(
            @PathVariable Long companyId) {
        return ResponseEntity.ok(Map.of(
                "message", hrApprovalService.rejectHR(companyId)
        ));
    }
}
