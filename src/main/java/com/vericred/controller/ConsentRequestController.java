
package com.vericred.controller;

import com.vericred.entity.ConsentRequest;
import com.vericred.service.ConsentRequestService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/hr/consent")
@PreAuthorize("hasRole('HR_RECRUITER')")
public class ConsentRequestController {

    private final ConsentRequestService consentRequestService;

    public ConsentRequestController(
            ConsentRequestService consentRequestService) {
        this.consentRequestService = consentRequestService;
    }

    @PostMapping("/request/{certificateId}")
    public ResponseEntity<ConsentRequest> requestAccess(
            @PathVariable String certificateId,
            Authentication authentication) {

        ConsentRequest request = consentRequestService.requestAccess(
                certificateId,
                authentication.getName()
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(request);
    }
}

