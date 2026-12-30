
package com.vericred.controller;

import com.vericred.dto.StudentRegistrationRequest;
import com.vericred.service.StudentRegistrationService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/college/students")
@PreAuthorize("hasRole('COLLEGE_ADMIN')")
public class StudentRegistrationController {

    private final StudentRegistrationService studentRegistrationService;

    public StudentRegistrationController(
            StudentRegistrationService studentRegistrationService) {
        this.studentRegistrationService = studentRegistrationService;
    }

    @PostMapping("/register")
    public ResponseEntity<Map<String, String>> registerStudent(
            @Valid @RequestBody StudentRegistrationRequest request,
            Authentication authentication) {

        String message = studentRegistrationService.registerStudent(
                request,
                authentication.getName()
        );

        return ResponseEntity.ok(Map.of("message", message));
    }
}

