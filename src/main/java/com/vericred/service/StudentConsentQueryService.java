
package com.vericred.service;

import com.vericred.dto.ConsentRequestResponse;
import com.vericred.entity.Student;
import com.vericred.repository.ConsentRequestRepository;
import com.vericred.repository.StudentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class StudentConsentQueryService {

    private final ConsentRequestRepository consentRequestRepository;
    private final StudentRepository studentRepository;

    public StudentConsentQueryService(
            ConsentRequestRepository consentRequestRepository,
            StudentRepository studentRepository) {
        this.consentRequestRepository = consentRequestRepository;
        this.studentRepository = studentRepository;
    }

    @Transactional(readOnly = true)
    public List<ConsentRequestResponse> getStudentRequests(String email) {

        Student student = studentRepository.findByUserEmail(email)
                .orElseThrow(() ->
                        new IllegalArgumentException("Student not found"));

        return consentRequestRepository.findByStudentId(student.getId())
                .stream()
                .map(request -> new ConsentRequestResponse(
                        request.getId(),
                        request.getHrCompany().getCompanyName(),
                        request.getCertificate().getCertificateId(),
                        request.getCertificate().getDocumentType(),
                        request.getStatus(),
                        request.getRequestedAt(),
                        request.getRequestedDurationDays(),
                        request.getExpiresAt(),
                        request.getRejectionReason()
                ))
                .toList();
    }
}

