package com.vericred.service;

import com.vericred.entity.ConsentRequest;
import com.vericred.enums.ConsentStatus;
import com.vericred.repository.ConsentRequestRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class ConsentApprovalService {

    private final ConsentRequestRepository consentRequestRepository;
    private final ConsentNotificationService notificationService;

    public ConsentApprovalService(
            ConsentRequestRepository consentRequestRepository,
            ConsentNotificationService notificationService) {
        this.consentRequestRepository = consentRequestRepository;
        this.notificationService = notificationService;
    }

    @Transactional
    public ConsentRequest approveRequest(
            Long requestId,
            String studentEmail,
            Integer durationDays) {

        if (durationDays == null || durationDays <= 0) {
            throw new IllegalArgumentException(
                    "Consent duration must be greater than zero");
        }

        ConsentRequest request = consentRequestRepository.findById(requestId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Consent request not found"));

        verifyStudentOwnership(request, studentEmail);

        if (request.getStatus() != ConsentStatus.PENDING) {
            throw new IllegalStateException(
                    "Only pending requests can be approved");
        }

        LocalDateTime now = LocalDateTime.now();

        request.setStatus(ConsentStatus.APPROVED);
        request.setRequestedDurationDays(durationDays);
        request.setApprovedAt(now);
        request.setExpiresAt(now.plusDays(durationDays));
        request.setRejectionReason(null);

        ConsentRequest saved = consentRequestRepository.save(request);

        notificationService.notifyHROfDecision(saved, "APPROVED");

        return saved;
    }

    @Transactional
    public ConsentRequest rejectRequest(
            Long requestId,
            String studentEmail,
            String reason) {

        ConsentRequest request = consentRequestRepository.findById(requestId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Consent request not found"));

        verifyStudentOwnership(request, studentEmail);

        if (request.getStatus() != ConsentStatus.PENDING) {
            throw new IllegalStateException(
                    "Only pending requests can be rejected");
        }

        request.setStatus(ConsentStatus.REJECTED);
        request.setRejectionReason(reason);

        ConsentRequest saved = consentRequestRepository.save(request);

        notificationService.notifyHROfDecision(saved, "REJECTED");

        return saved;
    }

    @Transactional
    public ConsentRequest revokeAccess(
            Long requestId,
            String studentEmail) {

        ConsentRequest request = consentRequestRepository.findById(requestId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Consent request not found"));

        verifyStudentOwnership(request, studentEmail);

        if (request.getStatus() != ConsentStatus.APPROVED) {
            throw new IllegalStateException(
                    "Only approved access can be revoked");
        }

        request.setStatus(ConsentStatus.REVOKED);

        ConsentRequest saved = consentRequestRepository.save(request);

        notificationService.notifyHROfRevocation(saved);

        return saved;
    }

    private void verifyStudentOwnership(
            ConsentRequest request, String studentEmail) {

        if (!request.getStudent().getUser().getEmail()
                .equalsIgnoreCase(studentEmail)) {
            throw new IllegalStateException(
                    "You cannot manage another student's consent request");
        }
    }
}