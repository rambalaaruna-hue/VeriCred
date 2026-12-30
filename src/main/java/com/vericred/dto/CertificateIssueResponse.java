package com.vericred.dto;

import com.vericred.enums.CertificateStatus;
import com.vericred.enums.DocumentType;

import java.time.LocalDateTime;

public record CertificateIssueResponse(
        String certificateId,
        DocumentType documentType,
        CertificateStatus status,
        LocalDateTime issuedAt,
        String qrCodePath
) {
}