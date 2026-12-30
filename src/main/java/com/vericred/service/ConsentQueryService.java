package com.vericred.service;

import com.vericred.dto.ConsentResponse;
import com.vericred.entity.ConsentRequest;
import com.vericred.entity.Student;
import com.vericred.repository.ConsentRequestRepository;
import com.vericred.repository.StudentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ConsentQueryService {

    private final ConsentRequestRepository consentRequestRepository;
    private final StudentRepository studentRepository;

    public ConsentQueryService(
            ConsentRequestRepository consentRequestRepository,
            StudentRepository studentRepository) {
        this.consentRequestRepository = consentRequestRepository;
        this.studentRepository = studentRepository;
    }

    @Transactional(readOnly = true)
    public List<ConsentResponse> getStudentRequests(String email) {

        Student student = studentRepository.findByUserEmail(email)
                .orElseThrow(() ->
                        new IllegalArgumentException("Student not found"));

        List<ConsentRequest> requests =
                consentRequestRepository.findByStudentId(student.getId());

        return requests.stream()
                .map(request -> new ConsentResponse(
                        request.getId(),
                        request.getHrCompany().getCompanyName(),
                        request.getCertificate().getCertificateId(),
                        request.getStatus(),
                        request.getRequestedAt(),
                        request.getApprovedAt(),
                        request.getExpiresAt(),
                        request.getRequestedDurationDays(),
                        request.getRejectionReason()
                ))
                .toList();
    }
}
