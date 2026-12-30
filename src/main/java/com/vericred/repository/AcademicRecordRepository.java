package com.vericred.repository;

import com.vericred.entity.AcademicRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AcademicRecordRepository
        extends JpaRepository<AcademicRecord, Long> {

    List<AcademicRecord> findByStudentIdOrderBySemesterAsc(Long studentId);

    List<AcademicRecord> findByStudent_User_EmailOrderBySemesterAsc(String email);

    List<AcademicRecord> findByStudent_College_Admin_EmailOrderBySemesterAsc(
            String adminEmail);

    Optional<AcademicRecord> findByStudentIdAndAcademicYearAndSemester(
            Long studentId, String academicYear, Integer semester);
}
