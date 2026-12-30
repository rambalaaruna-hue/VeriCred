
package com.vericred.service;

import com.vericred.dto.StudentResponse;
import com.vericred.entity.Student;
import com.vericred.repository.StudentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class StudentAdminService {

    private final StudentRepository studentRepository;

    public StudentAdminService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    @Transactional(readOnly = true)
    public List<StudentResponse> getCollegeStudents(String adminEmail) {

        return studentRepository.findByCollege_Admin_Email(adminEmail)
                .stream()
                .map(student -> new StudentResponse(
                        student.getId(),
                        student.getUser().getFullName(),
                        student.getUser().getEmail(),
                        student.getRollNumber(),
                        student.getApaarId(),
                        student.getDegree(),
                        student.getBranch(),
                        student.getAdmissionYear(),
                        student.getGraduationYear(),
                        student.getCollege().getCollegeName()
                ))
                .toList();
    }
}
