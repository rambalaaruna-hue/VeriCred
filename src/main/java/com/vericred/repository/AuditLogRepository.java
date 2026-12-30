package com.vericred.repository;

import com.vericred.entity.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {

    List<AuditLog> findByStudentIdOrderByAccessedAtDesc(Long studentId);

    List<AuditLog> findByHrCompanyIdOrderByAccessedAtDesc(Long hrCompanyId);

    List<AuditLog> findByCertificateIdOrderByAccessedAtDesc(Long certificateId);

    List<AuditLog> findByStudent_User_EmailOrderByAccessedAtDesc(String email);

    List<AuditLog> findByHrCompany_User_EmailOrderByAccessedAtDesc(String email);
}