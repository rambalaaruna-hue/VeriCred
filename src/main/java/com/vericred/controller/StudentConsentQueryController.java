
package com.vericred.controller;

import com.vericred.dto.ConsentRequestResponse;
import com.vericred.service.StudentConsentQueryService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/student/consent")
@PreAuthorize("hasRole('STUDENT')")
public class StudentConsentQueryController {

    private final StudentConsentQueryService queryService;

    public StudentConsentQueryController(
            StudentConsentQueryService queryService) {
        this.queryService = queryService;
    }

    @GetMapping("/requests")
    public ResponseEntity<List<ConsentRequestResponse>> getRequests(
            Authentication authentication) {

        return ResponseEntity.ok(
                queryService.getStudentRequests(authentication.getName())
        );
    }
}

