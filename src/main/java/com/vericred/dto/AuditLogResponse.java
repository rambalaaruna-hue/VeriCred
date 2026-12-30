package com.vericred.dto;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class AuditLogResponse {

    private Long id;
    private String companyName;
    private String certificateId;
    private String action;
    private String ipAddress;
    private LocalDateTime accessedAt;
}
