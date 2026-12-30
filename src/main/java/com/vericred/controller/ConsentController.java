package com.vericred.controller;

import com.vericred.dto.ConsentResponse;
import com.vericred.entity.ConsentRequest;
import com.vericred.service.ConsentApprovalService;
import com.vericred.service.ConsentQueryService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/student/consent")
@PreAuthorize("hasRole('STUDENT')")
public class ConsentController {

    private final ConsentApprovalService consentApprovalService;
    private final ConsentQueryService consentQueryService;

    public ConsentController(
            ConsentApprovalService consentApprovalService,
            ConsentQueryService consentQueryService) {
        this.consentApprovalService = consentApprovalService;
        this.consentQueryService = consentQueryService;
    }

    @GetMapping
    public ResponseEntity<List<ConsentResponse>> getMyRequests(
            Authentication authentication) {

        return ResponseEntity.ok(
                consentQueryService.getStudentRequests(authentication.getName()));
    }

    @PostMapping("/{requestId}/approve")
    public ResponseEntity<Map<String, Object>> approveRequest(
            @PathVariable Long requestId,
            @RequestParam Integer durationDays,
            Authentication authentication) {

        ConsentRequest request = consentApprovalService.approveRequest(
                requestId, authentication.getName(), durationDays);

        return ResponseEntity.ok(Map.of(
                "message", "Consent approved successfully",
                "status", request.getStatus(),
                "expiresAt", request.getExpiresAt()
        ));
    }

    @PostMapping("/{requestId}/reject")
    public ResponseEntity<Map<String, Object>> rejectRequest(
            @PathVariable Long requestId,
            @RequestParam(required = false) String reason,
            Authentication authentication) {

        ConsentRequest request = consentApprovalService.rejectRequest(
                requestId, authentication.getName(), reason);

        return ResponseEntity.ok(Map.of(
                "message", "Consent request rejected",
                "status", request.getStatus()
        ));
    }

    @PostMapping("/{requestId}/revoke")
    public ResponseEntity<Map<String, Object>> revokeAccess(
            @PathVariable Long requestId,
            Authentication authentication) {

        ConsentRequest request = consentApprovalService.revokeAccess(
                requestId, authentication.getName());

        return ResponseEntity.ok(Map.of(
                "message", "Document access revoked successfully",
                "status", request.getStatus()
        ));
    }
}