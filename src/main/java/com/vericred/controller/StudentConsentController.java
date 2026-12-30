
package com.vericred.controller;

import com.vericred.dto.ConsentDecisionRequest;
import com.vericred.entity.ConsentRequest;
import com.vericred.service.StudentConsentService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/student/consent")
@PreAuthorize("hasRole('STUDENT')")
public class StudentConsentController {

    private final StudentConsentService studentConsentService;

    public StudentConsentController(
            StudentConsentService studentConsentService) {
        this.studentConsentService = studentConsentService;
    }

    @PatchMapping("/{requestId}/approve")
    public ResponseEntity<ConsentRequest> approveRequest(
            @PathVariable Long requestId,
            @Valid @RequestBody ConsentDecisionRequest request,
            Authentication authentication) {

        return ResponseEntity.ok(
                studentConsentService.approveRequest(
                        requestId,
                        request.getDurationDays(),
                        authentication.getName()
                )
        );
    }

    @PatchMapping("/{requestId}/reject")
    public ResponseEntity<ConsentRequest> rejectRequest(
            @PathVariable Long requestId,
            @RequestBody ConsentDecisionRequest request,
            Authentication authentication) {

        return ResponseEntity.ok(
                studentConsentService.rejectRequest(
                        requestId,
                        request.getRejectionReason(),
                        authentication.getName()
                )
        );
    }

    @PatchMapping("/{requestId}/revoke")
    public ResponseEntity<ConsentRequest> revokeAccess(
            @PathVariable Long requestId,
            Authentication authentication) {

        return ResponseEntity.ok(
                studentConsentService.revokeAccess(
                        requestId,
                        authentication.getName()
                )
        );
    }
}

