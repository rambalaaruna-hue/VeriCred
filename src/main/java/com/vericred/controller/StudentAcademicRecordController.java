package com.vericred.controller;

import com.vericred.dto.AcademicRecordResponse;
import com.vericred.service.StudentAcademicRecordService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/student/academic-records")
@PreAuthorize("hasRole('STUDENT')")
public class StudentAcademicRecordController {

    private final StudentAcademicRecordService academicRecordService;

    public StudentAcademicRecordController(
            StudentAcademicRecordService academicRecordService) {
        this.academicRecordService = academicRecordService;
    }

    @GetMapping
    public ResponseEntity<List<AcademicRecordResponse>> getMyAcademicRecords(
            Authentication authentication) {

        return ResponseEntity.ok(
                academicRecordService.getStudentRecords(authentication.getName()));
    }
}
