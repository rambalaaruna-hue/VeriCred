
package com.vericred.service;

import com.vericred.entity.HRCompany;
import com.vericred.enums.HRStatus;
import com.vericred.repository.HRCompanyRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class HRApprovalService {

    private final HRCompanyRepository hrCompanyRepository;

    public HRApprovalService(HRCompanyRepository hrCompanyRepository) {
        this.hrCompanyRepository = hrCompanyRepository;
    }

    @Transactional
    public String approveHR(Long companyId) {

        HRCompany company = hrCompanyRepository.findById(companyId)
                .orElseThrow(() ->
                        new IllegalArgumentException("HR company not found."));

        if (company.getStatus() != HRStatus.PENDING_APPROVAL) {
            throw new IllegalArgumentException(
                    "Only pending HR registrations can be approved."
            );
        }

        company.setStatus(HRStatus.VERIFIED_HR);
        hrCompanyRepository.save(company);

        return "HR company approved successfully.";
    }

    @Transactional
    public String rejectHR(Long companyId) {

        HRCompany company = hrCompanyRepository.findById(companyId)
                .orElseThrow(() ->
                        new IllegalArgumentException("HR company not found."));

        if (company.getStatus() != HRStatus.PENDING_APPROVAL) {
            throw new IllegalArgumentException(
                    "Only pending HR registrations can be rejected."
            );
        }

        company.setStatus(HRStatus.REJECTED);
        hrCompanyRepository.save(company);

        return "HR company rejected successfully.";
    }
}

