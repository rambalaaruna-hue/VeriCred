package com.vericred.controller;

import com.vericred.dto.OtpRequest;
import com.vericred.dto.PasswordResetRequest;
import com.vericred.service.PasswordResetService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class PasswordResetController {

    private final PasswordResetService passwordResetService;

    public PasswordResetController(PasswordResetService passwordResetService) {
        this.passwordResetService = passwordResetService;
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<Map<String, String>> forgotPassword(
            @Valid @RequestBody OtpRequest request) {

        passwordResetService.sendResetOtp(request.getEmail());

        return ResponseEntity.ok(Map.of(
                "message",
                "If the account exists, an OTP has been sent to your email."
        ));
    }

    @PostMapping("/reset-password")
    public ResponseEntity<Map<String, String>> resetPassword(
            @Valid @RequestBody PasswordResetRequest request) {

        passwordResetService.resetPassword(request);

        return ResponseEntity.ok(Map.of(
                "message", "Password reset successfully."
        ));
    }
}