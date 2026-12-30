
package com.vericred.dto;

import com.vericred.enums.CertificateStatus;
import com.vericred.enums.DocumentType;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
public class PublicCertificateResponse {

    private String certificateId;
    private String studentName;
    private String degree;
    private Integer graduationYear;
    private DocumentType documentType;
    private CertificateStatus status;
    private LocalDateTime issuedAt;
}

