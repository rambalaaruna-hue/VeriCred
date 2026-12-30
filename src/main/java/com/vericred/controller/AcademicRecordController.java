package com.vericred.controller;

import com.vericred.dto.AcademicRecordRequest;
import com.vericred.dto.AcademicRecordResponse;
import com.vericred.entity.AcademicRecord;
import com.vericred.service.AcademicRecordService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/college/academic-records")
@PreAuthorize("hasRole('COLLEGE_ADMIN')")
public class AcademicRecordController {

    private final AcademicRecordService academicRecordService;

    public AcademicRecordController(AcademicRecordService academicRecordService) {
        this.academicRecordService = academicRecordService;
    }

    @PostMapping
    public ResponseEntity<AcademicRecordResponse> addAcademicRecord(
            @Valid @RequestBody AcademicRecordRequest request,
            Authentication authentication) {

        AcademicRecord record = academicRecordService.addAcademicRecord(
                request, authentication.getName());

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new AcademicRecordResponse(record));
    }
}
