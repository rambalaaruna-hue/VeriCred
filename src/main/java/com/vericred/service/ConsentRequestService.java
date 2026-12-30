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

import java.time.LocalDateTime;

@Service
public class ConsentRequestService {

    private final CertificateRepository certificateRepository;
    private final HRCompanyRepository hrCompanyRepository;
    private final ConsentRequestRepository consentRequestRepository;
    private final ConsentNotificationService notificationService;

    public ConsentRequestService(
            CertificateRepository certificateRepository,
            HRCompanyRepository hrCompanyRepository,
            ConsentRequestRepository consentRequestRepository,
            ConsentNotificationService notificationService) {

        this.certificateRepository = certificateRepository;
        this.hrCompanyRepository = hrCompanyRepository;
        this.consentRequestRepository = consentRequestRepository;
        this.notificationService = notificationService;
    }

    @Transactional
    public ConsentRequest requestAccess(
            String certificateId,
            String hrEmail) {

        HRCompany hrCompany = hrCompanyRepository
                .findByUserEmail(hrEmail)
                .orElseThrow(() ->
                        new IllegalArgumentException("HR company not found"));

        if (hrCompany.getStatus() != HRStatus.VERIFIED_HR) {
            throw new IllegalStateException(
                    "Your company must be verified before requesting access");
        }

        Certificate certificate = certificateRepository
                .findByCertificateId(certificateId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Certificate not found"));

        if (certificate.getStatus() != CertificateStatus.ACTIVE) {
            throw new IllegalStateException(
                    "This certificate is not active");
        }

        boolean alreadyPending =
                consentRequestRepository
                        .existsByStudentIdAndHrCompanyIdAndCertificateIdAndStatus(
                                certificate.getStudent().getId(),
                                hrCompany.getId(),
                                certificate.getId(),
                                ConsentStatus.PENDING);

        boolean alreadyApproved =
                consentRequestRepository
                        .existsByStudentIdAndHrCompanyIdAndCertificateIdAndStatus(
                                certificate.getStudent().getId(),
                                hrCompany.getId(),
                                certificate.getId(),
                                ConsentStatus.APPROVED);

        if (alreadyPending || alreadyApproved) {
            throw new IllegalStateException(
                    "A pending or approved access request already exists");
        }

        ConsentRequest request = new ConsentRequest();

        request.setStudent(certificate.getStudent());
        request.setHrCompany(hrCompany);
        request.setCertificate(certificate);
        request.setStatus(ConsentStatus.PENDING);
        request.setRequestedAt(LocalDateTime.now());
        request.setReminderCount(0);
        request.setRequestedDurationDays(0);

        ConsentRequest savedRequest =
                consentRequestRepository.save(request);

        notificationService.notifyStudentOfNewRequest(savedRequest);

        return savedRequest;
    }
}