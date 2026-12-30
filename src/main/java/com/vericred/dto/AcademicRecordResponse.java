package com.vericred.dto;

import com.vericred.entity.AcademicRecord;
import lombok.Getter;

import java.util.List;

@Getter
public class AcademicRecordResponse {

    private final Long id;
    private final String rollNumber;
    private final String academicYear;
    private final Integer semester;
    private final Double totalMarks;
    private final Double maximumMarks;
    private final Double sgpa;
    private final List<SubjectResponse> subjectMarks;

    public AcademicRecordResponse(AcademicRecord record) {
        this.id = record.getId();
        this.rollNumber = record.getStudent().getRollNumber();
        this.academicYear = record.getAcademicYear();
        this.semester = record.getSemester();
        this.totalMarks = record.getTotalMarks();
        this.maximumMarks = record.getMaximumMarks();
        this.sgpa = record.getSgpa();

        this.subjectMarks = record.getSubjectMarks().stream()
                .map(SubjectResponse::new)
                .toList();
    }

    @Getter
    public static class SubjectResponse {
        private final String subjectCode;
        private final String subjectName;
        private final Double credits;
        private final Double marksObtained;
        private final Double maximumMarks;
        private final String grade;
        private final String result;

        public SubjectResponse(com.vericred.entity.SubjectMark mark) {
            this.subjectCode = mark.getSubjectCode();
            this.subjectName = mark.getSubjectName();
            this.credits = mark.getCredits();
            this.marksObtained = mark.getMarksObtained();
            this.maximumMarks = mark.getMaximumMarks();
            this.grade = mark.getGrade();
            this.result = mark.getResult();
        }
    }
}