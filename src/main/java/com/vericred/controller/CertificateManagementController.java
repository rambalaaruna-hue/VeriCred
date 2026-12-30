
package com.vericred.controller;

import java.util.Map;
import com.vericred.entity.Certificate;
import com.vericred.service.CertificateManagementService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/college/certificates")
@PreAuthorize("hasRole('COLLEGE_ADMIN')")
public class CertificateManagementController {

    private final CertificateManagementService managementService;

    public CertificateManagementController(
            CertificateManagementService managementService) {
        this.managementService = managementService;
    }

    @PatchMapping("/{certificateId}/revoke")
    public ResponseEntity<Map<String, Object>> revokeCertificate(
            @PathVariable String certificateId,
            Authentication authentication) {

        Certificate certificate = managementService.revokeCertificate(
                certificateId,
                authentication.getName()
        );

        return ResponseEntity.ok(Map.of(
                "certificateId", certificate.getCertificateId(),
                "documentType", certificate.getDocumentType(),
                "status", certificate.getStatus(),
                "issuedAt", certificate.getIssuedAt()
        ));
    }
}

