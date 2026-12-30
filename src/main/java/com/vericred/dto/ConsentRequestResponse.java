
package com.vericred.dto;

import com.vericred.enums.ConsentStatus;
import com.vericred.enums.DocumentType;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
public class ConsentRequestResponse {

    private Long requestId;
    private String companyName;
    private String certificateId;
    private DocumentType documentType;
    private ConsentStatus status;
    private LocalDateTime requestedAt;
    private Integer requestedDurationDays;
    private LocalDateTime expiresAt;
    private String rejectionReason;
}
