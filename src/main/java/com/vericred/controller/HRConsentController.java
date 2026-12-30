package com.vericred.controller;

import com.vericred.entity.ConsentRequest;
import com.vericred.service.ConsentRequestService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/hr/consent")
@PreAuthorize("hasRole('HR_RECRUITER')")
public class HRConsentController {

    private final ConsentRequestService consentRequestService;

    public HRConsentController(ConsentRequestService consentRequestService) {
        this.consentRequestService = consentRequestService;
    }

    @PostMapping("/request")
    public ResponseEntity<Map<String, Object>> requestAccess(
            @RequestParam String certificateId,
            Authentication authentication) {

        ConsentRequest request = consentRequestService.requestAccess(
                certificateId,
                authentication.getName()
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                "message", "Access request sent successfully",
                "requestId", request.getId(),
                "status", request.getStatus()
        ));
    }
}