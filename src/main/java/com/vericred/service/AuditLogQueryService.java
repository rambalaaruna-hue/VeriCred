package com.vericred.service;

import com.vericred.dto.AuditLogResponse;
import com.vericred.entity.AuditLog;
import com.vericred.repository.AuditLogRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AuditLogQueryService {

    private final AuditLogRepository auditLogRepository;

    public AuditLogQueryService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    @Transactional(readOnly = true)
    public List<AuditLogResponse> getStudentAuditLogs(String email) {
        return auditLogRepository
                .findByStudent_User_EmailOrderByAccessedAtDesc(email)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<AuditLogResponse> getHrAuditLogs(String email) {
        return auditLogRepository
                .findByHrCompany_User_EmailOrderByAccessedAtDesc(email)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private AuditLogResponse toResponse(AuditLog log) {
        return new AuditLogResponse(
                log.getId(),
                log.getHrCompany().getCompanyName(),
                log.getCertificate().getCertificateId(),
                log.getAction(),
                log.getIpAddress(),
                log.getAccessedAt()
        );
    }
}