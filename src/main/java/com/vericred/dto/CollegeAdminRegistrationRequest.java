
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
public class CollegeAdminRegistrationRequest {

    @NotBlank(message = "Admin name is required")
    private String fullName;

    @NotBlank(message = "Admin email is required")
    @Email(message = "Enter a valid email address")
    private String email;

    @NotBlank(message = "Password is required")
    @Size(min = 8, message = "Password must contain at least 8 characters")
    private String password;

    @NotBlank(message = "College name is required")
    private String collegeName;

    @NotBlank(message = "College code is required")
    private String collegeCode;

    @NotBlank(message = "University name is required")
    private String universityName;

    @NotBlank(message = "College address is required")
    private String address;
}

