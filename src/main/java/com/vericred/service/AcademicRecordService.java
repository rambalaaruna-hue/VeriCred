package com.vericred.service;

import com.vericred.dto.AcademicRecordRequest;
import com.vericred.entity.AcademicRecord;
import com.vericred.entity.Student;
import com.vericred.entity.SubjectMark;
import com.vericred.repository.AcademicRecordRepository;
import com.vericred.repository.StudentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AcademicRecordService {

    private final AcademicRecordRepository academicRecordRepository;
    private final StudentRepository studentRepository;

    public AcademicRecordService(
            AcademicRecordRepository academicRecordRepository,
            StudentRepository studentRepository) {
        this.academicRecordRepository = academicRecordRepository;
        this.studentRepository = studentRepository;
    }

    @Transactional
    public AcademicRecord addAcademicRecord(
            AcademicRecordRequest request, String adminEmail) {

        Student student = studentRepository
                .findByRollNumber(request.getRollNumber())
                .orElseThrow(() ->
                        new IllegalArgumentException("Student not found"));

        if (!student.getCollege().getAdmin().getEmail().equalsIgnoreCase(adminEmail)) {
            throw new IllegalStateException(
                    "You cannot add marks for students outside your college");
        }

        if (academicRecordRepository
                .findByStudentIdAndAcademicYearAndSemester(
                        student.getId(),
                        request.getAcademicYear(),
                        request.getSemester())
                .isPresent()) {
            throw new IllegalStateException(
                    "Academic record already exists for this semester");
        }

        AcademicRecord record = new AcademicRecord();
        record.setStudent(student);
        record.setAcademicYear(request.getAcademicYear());
        record.setSemester(request.getSemester());

        double totalMarks = 0;
        double maximumMarks = 0;

        for (AcademicRecordRequest.SubjectMarkRequest subjectRequest
                : request.getSubjectMarks()) {

            if (subjectRequest.getMarksObtained()
                    > subjectRequest.getMaximumMarks()) {
                throw new IllegalArgumentException(
                        "Obtained marks cannot exceed maximum marks");
            }

            SubjectMark subjectMark = new SubjectMark();
            subjectMark.setAcademicRecord(record);
            subjectMark.setSubjectCode(subjectRequest.getSubjectCode());
            subjectMark.setSubjectName(subjectRequest.getSubjectName());
            subjectMark.setCredits(subjectRequest.getCredits());
            subjectMark.setMarksObtained(subjectRequest.getMarksObtained());
            subjectMark.setMaximumMarks(subjectRequest.getMaximumMarks());
            subjectMark.setGrade(subjectRequest.getGrade());
            subjectMark.setResult(subjectRequest.getResult());

            record.getSubjectMarks().add(subjectMark);

            totalMarks += subjectRequest.getMarksObtained();
            maximumMarks += subjectRequest.getMaximumMarks();
        }

        record.setTotalMarks(totalMarks);
        record.setMaximumMarks(maximumMarks);

        return academicRecordRepository.save(record);
    }
}