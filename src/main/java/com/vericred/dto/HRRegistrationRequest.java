package com.vericred.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class HRRegistrationRequest {

    @NotBlank
    private String fullName;

    @NotBlank
    @Email
    private String companyEmail;

    @NotBlank
    @Size(min = 8, message = "Password must contain at least 8 characters")
    private String password;

    @NotBlank
    private String companyName;

    private String website;

    @NotBlank
    private String registrationNumber;
}