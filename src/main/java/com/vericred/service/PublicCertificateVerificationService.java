package com.vericred.service;

import java.io.IOException;
import java.nio.file.Files;
import com.vericred.dto.PublicCertificateResponse;
import com.vericred.entity.Certificate;
import com.vericred.repository.CertificateRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.file.Path;

@Service
public class PublicCertificateVerificationService {

    private final CertificateRepository certificateRepository;
    private final PdfValidationService pdfValidationService;
    private final DocumentHashService documentHashService;
    private final CertificateFileStorageService fileStorageService;

    public PublicCertificateVerificationService(
            CertificateRepository certificateRepository,
            PdfValidationService pdfValidationService,
            DocumentHashService documentHashService,
            CertificateFileStorageService fileStorageService) {

        this.certificateRepository = certificateRepository;
        this.pdfValidationService = pdfValidationService;
        this.documentHashService = documentHashService;
        this.fileStorageService = fileStorageService;
    }

    @Transactional(readOnly = true)
    public PublicCertificateResponse verifyCertificate(String certificateId) {

        Certificate certificate = certificateRepository
                .findByCertificateId(certificateId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Certificate not found"));

        Path storedFile = fileStorageService.getStoredFile(
                certificate.getDocumentFilePath()
        );
        boolean authentic;

        try {
            authentic = documentHashService.verifyHash(
                    Files.readAllBytes(storedFile),
                    certificate.getSha256Hash()
            );
        } catch (IOException e) {
            throw new IllegalStateException(
                    "Unable to read certificate PDF", e
            );
        }

        if (!authentic) {
            throw new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.UNPROCESSABLE_ENTITY,
                    "Certificate integrity verification failed"
            );
        }

        return new PublicCertificateResponse(
                certificate.getCertificateId(),
                certificate.getStudent().getUser().getFullName(),
                certificate.getDegree(),
                certificate.getGraduationYear(),
                certificate.getDocumentType(),
                certificate.getStatus(),
                certificate.getIssuedAt()
        );
    }
}