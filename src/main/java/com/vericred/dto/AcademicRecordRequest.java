package com.vericred.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class AcademicRecordRequest {

    @NotBlank
    private String rollNumber;

    @NotBlank
    private String academicYear;

    @NotNull
    @Min(1)
    @Max(8)
    private Integer semester;

    @NotEmpty
    @Valid
    private List<SubjectMarkRequest> subjectMarks;

    @Getter
    @Setter
    public static class SubjectMarkRequest {

        @NotBlank
        private String subjectCode;

        @NotBlank
        private String subjectName;

        @NotNull
        @DecimalMin("0.0")
        private Double credits;

        @NotNull
        @DecimalMin("0.0")
        private Double marksObtained;

        @NotNull
        @DecimalMin("0.1")
        private Double maximumMarks;

        @NotBlank
        private String grade;

        @NotBlank
        private String result;
    }
}
