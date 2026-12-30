package com.vericred.repository;

import com.vericred.entity.Certificate;
import com.vericred.enums.CertificateStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CertificateRepository extends JpaRepository<Certificate, Long> {

    Optional<Certificate> findByCertificateId(String certificateId);

    Optional<Certificate> findBySha256Hash(String sha256Hash);

    List<Certificate> findByStudentId(Long studentId);

    List<Certificate> findByStudentRollNumber(String rollNumber);

    List<Certificate> findByStudent_ApaarId(String apaarId);

    List<Certificate> findByStatus(CertificateStatus status);

    boolean existsByCertificateId(String certificateId);

    boolean existsBySha256Hash(String sha256Hash);
}