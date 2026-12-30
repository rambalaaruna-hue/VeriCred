package com.vericred.service;

import com.vericred.dto.AcademicRecordResponse;
import com.vericred.entity.AcademicRecord;
import com.vericred.repository.AcademicRecordRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class StudentAcademicRecordService {

    private final AcademicRecordRepository academicRecordRepository;

    public StudentAcademicRecordService(
            AcademicRecordRepository academicRecordRepository) {
        this.academicRecordRepository = academicRecordRepository;
    }

    @Transactional(readOnly = true)
    public List<AcademicRecordResponse> getStudentRecords(String email) {

        List<AcademicRecord> records =
                academicRecordRepository
                        .findByStudent_User_EmailOrderBySemesterAsc(email);

        return records.stream()
                .map(AcademicRecordResponse::new)
                .toList();
    }
}
