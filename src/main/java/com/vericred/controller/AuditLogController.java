package com.vericred.controller;

import com.vericred.dto.AuditLogResponse;
import com.vericred.service.AuditLogQueryService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/audit")
public class AuditLogController {

    private final AuditLogQueryService auditLogQueryService;

    public AuditLogController(AuditLogQueryService auditLogQueryService) {
        this.auditLogQueryService = auditLogQueryService;
    }

    @GetMapping("/student")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<List<AuditLogResponse>> getStudentAuditLogs(
            Authentication authentication) {

        return ResponseEntity.ok(
                auditLogQueryService.getStudentAuditLogs(authentication.getName()));
    }

    @GetMapping("/hr")
    @PreAuthorize("hasRole('HR_RECRUITER')")
    public ResponseEntity<List<AuditLogResponse>> getHrAuditLogs(
            Authentication authentication) {

        return ResponseEntity.ok(
                auditLogQueryService.getHrAuditLogs(authentication.getName()));
    }
}
