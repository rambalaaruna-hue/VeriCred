package com.vericred.dto;

import com.vericred.enums.ConsentStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
public class ConsentResponse {

    private Long requestId;
    private String companyName;
    private String certificateId;
    private ConsentStatus status;
    private LocalDateTime requestedAt;
    private LocalDateTime approvedAt;
    private LocalDateTime expiresAt;
    private Integer requestedDurationDays;
    private String rejectionReason;
}