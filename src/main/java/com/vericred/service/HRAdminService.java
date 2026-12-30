
package com.vericred.service;

import com.vericred.dto.HRCompanyResponse;
import com.vericred.enums.HRStatus;
import com.vericred.repository.HRCompanyRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class HRAdminService {

    private final HRCompanyRepository hrCompanyRepository;

    public HRAdminService(HRCompanyRepository hrCompanyRepository) {
        this.hrCompanyRepository = hrCompanyRepository;
    }

    public List<HRCompanyResponse> getPendingHRCompanies() {

        return hrCompanyRepository.findByStatus(HRStatus.PENDING_APPROVAL)
                .stream()
                .map(company -> new HRCompanyResponse(
                        company.getId(),
                        company.getCompanyName(),
                        company.getCompanyEmail(),
                        company.getWebsite(),
                        company.getRegistrationNumber(),
                        company.getStatus(),
                        company.getRegisteredAt()
                ))
                .toList();
    }
}

