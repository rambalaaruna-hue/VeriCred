
package com.vericred.controller;

import com.vericred.dto.StudentResponse;
import com.vericred.service.StudentAdminService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/college/students")
@PreAuthorize("hasRole('COLLEGE_ADMIN')")
public class StudentAdminController {

    private final StudentAdminService studentAdminService;

    public StudentAdminController(StudentAdminService studentAdminService) {
        this.studentAdminService = studentAdminService;
    }

    @GetMapping
    public ResponseEntity<List<StudentResponse>> getStudents(
            Authentication authentication) {

        return ResponseEntity.ok(
                studentAdminService.getCollegeStudents(
                        authentication.getName()
                )
        );
    }
}
