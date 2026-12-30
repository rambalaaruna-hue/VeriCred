package com.vericred.controller;

import com.vericred.dto.CertificateIssueRequest;
import com.vericred.dto.CertificateIssueResponse;
import com.vericred.entity.Certificate;
import com.vericred.service.CertificateIssuanceService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/college/certificates")
@PreAuthorize("hasRole('COLLEGE_ADMIN')")
public class CertificateController {

    private final CertificateIssuanceService issuanceService;

    public CertificateController(CertificateIssuanceService issuanceService) {
        this.issuanceService = issuanceService;
    }

    @PostMapping(value = "/issue", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<CertificateIssueResponse> issueCertificate(
            @Valid @RequestPart("details") CertificateIssueRequest request,
            @RequestPart("file") MultipartFile file,
            Authentication authentication) {

        Certificate certificate = issuanceService.issueCertificate(
                request, file, authentication.getName()
        );

        CertificateIssueResponse response = new CertificateIssueResponse(
                certificate.getCertificateId(),
                certificate.getDocumentType(),
                certificate.getStatus(),
                certificate.getIssuedAt(),
                certificate.getQrCodePath()
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}