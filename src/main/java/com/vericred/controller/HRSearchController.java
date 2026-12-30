package com.vericred.controller;

import com.vericred.dto.HRSearchResponse;
import com.vericred.service.HRSearchService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/hr/search")
@PreAuthorize("hasRole('HR_RECRUITER')")
public class HRSearchController {

    private final HRSearchService hrSearchService;

    public HRSearchController(HRSearchService hrSearchService) {
        this.hrSearchService = hrSearchService;
    }

    @GetMapping("/certificate/{certificateId}")
    public ResponseEntity<List<HRSearchResponse>> searchByCertificateId(
            @PathVariable String certificateId,
            Authentication authentication) {

        return ResponseEntity.ok(
                hrSearchService.searchByCertificateId(
                        certificateId, authentication.getName()));
    }

    @GetMapping("/roll/{rollNumber}")
    public ResponseEntity<List<HRSearchResponse>> searchByRollNumber(
            @PathVariable String rollNumber,
            Authentication authentication) {

        return ResponseEntity.ok(
                hrSearchService.searchByRollNumber(
                        rollNumber, authentication.getName()));
    }

    @GetMapping("/apaar/{apaarId}")
    public ResponseEntity<List<HRSearchResponse>> searchByApaarId(
            @PathVariable String apaarId,
            Authentication authentication) {

        return ResponseEntity.ok(
                hrSearchService.searchByApaarId(
                        apaarId, authentication.getName()));
    }
}
