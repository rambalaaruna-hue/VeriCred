
package com.vericred.service;

import com.vericred.dto.ConsentDecisionRequest;
import com.vericred.entity.ConsentRequest;
import com.vericred.entity.Student;
import com.vericred.enums.ConsentStatus;
import com.vericred.repository.ConsentRequestRepository;
import com.vericred.repository.StudentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class StudentConsentService {

    private final ConsentRequestRepository consentRequestRepository;
    private final StudentRepository studentRepository;

    public StudentConsentService(
            ConsentRequestRepository consentRequestRepository,
            StudentRepository studentRepository) {
        this.consentRequestRepository = consentRequestRepository;
        this.studentRepository = studentRepository;
    }

    @Transactional
    public ConsentRequest approveRequest(
            Long requestId,
            Integer durationDays,
            String studentEmail) {

        Student student = getStudent(studentEmail);

        ConsentRequest request = getOwnedRequest(requestId, student);

        if (request.getStatus() != ConsentStatus.PENDING) {
            throw new IllegalStateException(
                    "Only pending requests can be approved");
        }

        if (durationDays == null || durationDays < 1 || durationDays > 365) {
            throw new IllegalArgumentException(
                    "Access duration must be between 1 and 365 days");
        }

        request.setStatus(ConsentStatus.APPROVED);
        request.setRequestedDurationDays(durationDays);
        request.setApprovedAt(LocalDateTime.now());
        request.setExpiresAt(LocalDateTime.now().plusDays(durationDays));

        return consentRequestRepository.save(request);
    }

    @Transactional
    public ConsentRequest rejectRequest(
            Long requestId,
            String reason,
            String studentEmail) {

        Student student = getStudent(studentEmail);

        ConsentRequest request = getOwnedRequest(requestId, student);

        if (request.getStatus() != ConsentStatus.PENDING) {
            throw new IllegalStateException(
                    "Only pending requests can be rejected");
        }

        request.setStatus(ConsentStatus.REJECTED);
        request.setRejectionReason(reason);

        return consentRequestRepository.save(request);
    }

    @Transactional
    public ConsentRequest revokeAccess(
            Long requestId,
            String studentEmail) {

        Student student = getStudent(studentEmail);

        ConsentRequest request = getOwnedRequest(requestId, student);

        if (request.getStatus() != ConsentStatus.APPROVED) {
            throw new IllegalStateException(
                    "Only approved access can be revoked");
        }

        request.setStatus(ConsentStatus.REVOKED);

        return consentRequestRepository.save(request);
    }

    private Student getStudent(String email) {
        return studentRepository.findByUserEmail(email)
                .orElseThrow(() ->
                        new IllegalArgumentException("Student not found"));
    }

    private ConsentRequest getOwnedRequest(
            Long requestId,
            Student student) {

        ConsentRequest request = consentRequestRepository.findById(requestId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Request not found"));

        if (!request.getStudent().getId().equals(student.getId())) {
            throw new IllegalArgumentException(
                    "You cannot manage another student's request");
        }

        return request;
    }
}

