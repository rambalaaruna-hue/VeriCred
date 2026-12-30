
package com.vericred.controller;

import com.vericred.dto.HRRegistrationRequest;
import com.vericred.service.HRRegistrationService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class HRRegistrationController {

    private final HRRegistrationService hrRegistrationService;

    public HRRegistrationController(
            HRRegistrationService hrRegistrationService) {
        this.hrRegistrationService = hrRegistrationService;
    }

    @PostMapping("/register-hr")
    public ResponseEntity<Map<String, String>> registerHR(
            @Valid @RequestBody HRRegistrationRequest request) {

        String message = hrRegistrationService.registerHR(request);

        return ResponseEntity.ok(Map.of("message", message));
    }
}
