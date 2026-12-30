
package com.vericred.service;

import com.vericred.entity.AuditLog;
import com.vericred.entity.Certificate;
import com.vericred.entity.HRCompany;
import com.vericred.repository.AuditLogRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class AuditLogService {

    private final AuditLogRepository auditLogRepository;

    public AuditLogService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    @Transactional
    public void recordAccess(
            HRCompany hrCompany,
            Certificate certificate,
            String action,
            String ipAddress) {

        AuditLog log = new AuditLog();

        log.setHrCompany(hrCompany);
        log.setStudent(certificate.getStudent());
        log.setCertificate(certificate);
        log.setAction(action);
        log.setIpAddress(ipAddress);
        log.setAccessedAt(LocalDateTime.now());

        auditLogRepository.save(log);
    }
}

