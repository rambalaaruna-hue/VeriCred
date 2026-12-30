package com.vericred.controller;

import com.vericred.dto.HRConsentResponse;
import com.vericred.service.HRConsentQueryService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/hr/consent")
@PreAuthorize("hasRole('HR_RECRUITER')")
public class HRConsentQueryController {

    private final HRConsentQueryService hrConsentQueryService;

    public HRConsentQueryController(
            HRConsentQueryService hrConsentQueryService) {
        this.hrConsentQueryService = hrConsentQueryService;
    }

    @GetMapping
    public ResponseEntity<List<HRConsentResponse>> getMyRequests(
            Authentication authentication) {

        return ResponseEntity.ok(
                hrConsentQueryService.getMyRequests(authentication.getName())
        );
    }
}