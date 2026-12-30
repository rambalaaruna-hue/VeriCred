package com.vericred.repository;

import com.vericred.entity.HRCompany;
import com.vericred.enums.HRStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface HRCompanyRepository extends JpaRepository<HRCompany, Long> {

    Optional<HRCompany> findByCompanyEmail(String companyEmail);

    Optional<HRCompany> findByUserEmail(String email);

    List<HRCompany> findByStatus(HRStatus status);

    boolean existsByCompanyEmail(String companyEmail);
}
