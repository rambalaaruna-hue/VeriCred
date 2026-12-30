
package com.vericred.dto;

import com.vericred.enums.HRStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
public class HRCompanyResponse {

    private Long id;
    private String companyName;
    private String companyEmail;
    private String website;
    private String registrationNumber;
    private HRStatus status;
    private LocalDateTime registeredAt;
}

