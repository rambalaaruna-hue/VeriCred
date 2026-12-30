package com.vericred.service;

import com.vericred.dto.HRSearchResponse;
import com.vericred.entity.Certificate;
import com.vericred.entity.HRCompany;
import com.vericred.enums.HRStatus;
import com.vericred.repository.CertificateRepository;
import com.vericred.repository.HRCompanyRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class HRSearchService {

    private final CertificateRepository certificateRepository;
    private final HRCompanyRepository hrCompanyRepository;

    public HRSearchService(
            CertificateRepository certificateRepository,
            HRCompanyRepository hrCompanyRepository) {
        this.certificateRepository = certificateRepository;
        this.hrCompanyRepository = hrCompanyRepository;
    }

    @Transactional(readOnly = true)
    public List<HRSearchResponse> searchByCertificateId(
            String certificateId, String hrEmail) {

        verifyHR(hrEmail);

        return certificateRepository.findByCertificateId(certificateId)
                .map(certificate -> List.of(toResponse(certificate)))
                .orElse(List.of());
    }

    @Transactional(readOnly = true)
    public List<HRSearchResponse> searchByRollNumber(
            String rollNumber, String hrEmail) {

        verifyHR(hrEmail);

        return certificateRepository.findByStudentRollNumber(rollNumber)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<HRSearchResponse> searchByApaarId(
            String apaarId, String hrEmail) {

        verifyHR(hrEmail);

        return certificateRepository.findByStudent_ApaarId(apaarId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private void verifyHR(String hrEmail) {

        HRCompany company = hrCompanyRepository.findByUserEmail(hrEmail)
                .orElseThrow(() ->
                        new IllegalArgumentException("HR company not found"));

        if (company.getStatus() != HRStatus.VERIFIED_HR) {
            throw new IllegalStateException(
                    "Your HR account is not verified");
        }
    }

    private HRSearchResponse toResponse(Certificate certificate) {

        return new HRSearchResponse(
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