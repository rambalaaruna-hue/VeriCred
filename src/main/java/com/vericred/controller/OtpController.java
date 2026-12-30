
package com.vericred.controller;

import com.vericred.dto.OtpRequest;
import com.vericred.dto.VerifyOtpRequest;
import com.vericred.service.EmailOtpService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class OtpController {

    private final EmailOtpService emailOtpService;

    public OtpController(EmailOtpService emailOtpService) {
        this.emailOtpService = emailOtpService;
    }

    @PostMapping("/send-otp")
    public ResponseEntity<Map<String, String>> sendOtp(
            @Valid @RequestBody OtpRequest request) {

        emailOtpService.generateAndSendOtp(request.getEmail());

        return ResponseEntity.ok(
                Map.of("message", "OTP sent successfully to your email.")
        );
    }

    @PostMapping("/verify-otp")
    public ResponseEntity<Map<String, String>> verifyOtp(
            @Valid @RequestBody VerifyOtpRequest request) {

        emailOtpService.verifyOtp(
                request.getEmail(),
                request.getOtp()
        );

        return ResponseEntity.ok(
                Map.of("message", "Email verified successfully.")
        );
    }
}

