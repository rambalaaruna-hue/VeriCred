package com.vericred.service;

import com.vericred.entity.Certificate;
import com.vericred.entity.ConsentRequest;
import com.vericred.entity.HRCompany;
import com.vericred.enums.CertificateStatus;
import com.vericred.enums.ConsentStatus;
import com.vericred.enums.HRStatus;
import com.vericred.repository.CertificateRepository;
import com.vericred.repository.ConsentRequestRepository;
import com.vericred.repository.HRCompanyRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;

@Service
public class HRDocumentAccessService {

    private final CertificateRepository certificateRepository;
    private final HRCompanyRepository hrCompanyRepository;
    private final ConsentRequestRepository consentRequestRepository;
    private final AuditLogService auditLogService;

    public HRDocumentAccessService(
            CertificateRepository certificateRepository,
            HRCompanyRepository hrCompanyRepository,
            ConsentRequestRepository consentRequestRepository,
            AuditLogService auditLogService) {

        this.certificateRepository = certificateRepository;
        this.hrCompanyRepository = hrCompanyRepository;
        this.consentRequestRepository = consentRequestRepository;
        this.auditLogService = auditLogService;
    }

    @Transactional(noRollbackFor = IllegalStateException.class)
    public Certificate accessDocument(
            String certificateId,
            String hrEmail,
            String action,
            String ipAddress) {

        HRCompany hrCompany = hrCompanyRepository
                .findByUserEmail(hrEmail)
                .orElseThrow(() ->
                        new IllegalArgumentException("HR company not found"));

        if (hrCompany.getStatus() != HRStatus.VERIFIED_HR) {
            throw new IllegalStateException("HR company is not verified");
        }

        Certificate certificate = certificateRepository
                .findByCertificateId(certificateId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Certificate not found"));

        if (certificate.getStatus() != CertificateStatus.ACTIVE) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Certificate is not active"
            );
        }

        ConsentRequest consent = consentRequestRepository
                .findFirstByStudentIdAndHrCompanyIdAndCertificateIdAndStatusOrderByApprovedAtDesc(
                        certificate.getStudent().getId(),
                        hrCompany.getId(),
                        certificate.getId(),
                        ConsentStatus.APPROVED
                )
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.FORBIDDEN,
                                "Student has not approved document access"));

        if (consent.getExpiresAt() == null ||
                !consent.getExpiresAt().isAfter(LocalDateTime.now())) {

            consent.setStatus(ConsentStatus.EXPIRED);
            consentRequestRepository.save(consent);

            throw new IllegalStateException(
                    "Document access has expired");
        }

        auditLogService.recordAccess(
                hrCompany,
                certificate,
                action,
                ipAddress
        );

        return certificate;
    }
}