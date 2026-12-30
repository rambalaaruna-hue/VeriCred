
package com.vericred.dto;

import com.vericred.enums.DocumentType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
public class CertificateIssueRequest {

    @NotBlank(message = "Student roll number is required")
    private String rollNumber;

    @NotNull(message = "Document type is required")
    private DocumentType documentType;

    @NotBlank(message = "Degree is required")
    private String degree;

    @NotBlank(message = "Branch is required")
    private String branch;

    @NotNull(message = "Graduation year is required")
    @Min(2000)
    @Max(2100)
    private Integer graduationYear;

    private Integer semester;

    @DecimalMin(value = "0.0", message = "CGPA cannot be negative")
    private BigDecimal cgpa;
}

