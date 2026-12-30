package com.vericred.service;

import com.vericred.dto.HRConsentResponse;
import com.vericred.entity.ConsentRequest;
import com.vericred.entity.HRCompany;
import com.vericred.repository.ConsentRequestRepository;
import com.vericred.repository.HRCompanyRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class HRConsentQueryService {

    private final HRCompanyRepository hrCompanyRepository;
    private final ConsentRequestRepository consentRequestRepository;

    public HRConsentQueryService(
            HRCompanyRepository hrCompanyRepository,
            ConsentRequestRepository consentRequestRepository) {
        this.hrCompanyRepository = hrCompanyRepository;
        this.consentRequestRepository = consentRequestRepository;
    }

    @Transactional(readOnly = true)
    public List<HRConsentResponse> getMyRequests(String hrEmail) {

        HRCompany hrCompany = hrCompanyRepository.findByUserEmail(hrEmail)
                .orElseThrow(() ->
                        new IllegalArgumentException("HR company not found"));

        return consentRequestRepository.findByHrCompanyId(hrCompany.getId())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private HRConsentResponse toResponse(ConsentRequest request) {
        return new HRConsentResponse(
                request.getId(),
                request.getCertificate().getCertificateId(),
                request.getStatus(),
                request.getRequestedAt(),
                request.getApprovedAt(),
                request.getExpiresAt(),
                request.getRejectionReason()
        );
    }
}