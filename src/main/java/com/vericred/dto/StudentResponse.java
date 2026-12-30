
package com.vericred.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class StudentResponse {

    private Long id;
    private String fullName;
    private String email;
    private String rollNumber;
    private String apaarId;
    private String degree;
    private String branch;
    private Integer admissionYear;
    private Integer graduationYear;
    private String collegeName;
}
