
package com.vericred.controller;

import com.vericred.dto.CollegeAdminRegistrationRequest;
import com.vericred.service.CollegeAdminService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/admin/colleges")
@PreAuthorize("hasRole('SUPER_ADMIN')")
public class CollegeAdminController {

    private final CollegeAdminService collegeAdminService;

    public CollegeAdminController(CollegeAdminService collegeAdminService) {
        this.collegeAdminService = collegeAdminService;
    }

    @PostMapping("/register")
    public ResponseEntity<Map<String, String>> registerCollege(
            @Valid @RequestBody CollegeAdminRegistrationRequest request) {

        String message =
                collegeAdminService.registerCollegeAdmin(request);

        return ResponseEntity.ok(Map.of("message", message));
    }
}

