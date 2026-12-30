
package com.vericred.controller;

import com.vericred.dto.PublicCertificateResponse;
import com.vericred.service.PublicCertificateVerificationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/public")
public class PublicCertificateController {

    private final PublicCertificateVerificationService verificationService;

    public PublicCertificateController(
            PublicCertificateVerificationService verificationService) {
        this.verificationService = verificationService;
    }

    @GetMapping("/verify/{certificateId}")
    public ResponseEntity<PublicCertificateResponse> verifyCertificate(
            @PathVariable String certificateId) {

        return ResponseEntity.ok(
                verificationService.verifyCertificate(certificateId)
        );
    }
}

