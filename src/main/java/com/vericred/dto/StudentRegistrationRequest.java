
package com.vericred.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
public class StudentRegistrationRequest {

    @NotBlank(message = "Full name is required")
    private String fullName;

    @NotBlank(message = "Email is required")
    @Email(message = "Enter a valid email address")
    private String email;

    @NotBlank(message = "Password is required")
    @Size(min = 8, message = "Password must contain at least 8 characters")
    private String password;

    @NotBlank(message = "Roll number is required")
    private String rollNumber;

    @NotBlank(message = "APAAR ID is required")
    private String apaarId;

    @NotBlank(message = "Degree is required")
    private String degree;

    @NotBlank(message = "Branch is required")
    private String branch;

    @NotNull(message = "Admission year is required")
    private Integer admissionYear;

    @NotNull(message = "Graduation year is required")
    private Integer graduationYear;

    @NotNull(message = "Date of birth is required")
    private LocalDate dateOfBirth;
}

