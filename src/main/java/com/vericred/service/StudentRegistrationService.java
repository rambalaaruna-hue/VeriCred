
package com.vericred.service;

import com.vericred.dto.StudentRegistrationRequest;
import com.vericred.entity.College;
import com.vericred.entity.Student;
import com.vericred.entity.User;
import com.vericred.enums.Role;
import com.vericred.repository.CollegeRepository;
import com.vericred.repository.StudentRepository;
import com.vericred.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class StudentRegistrationService {

    private final UserRepository userRepository;
    private final StudentRepository studentRepository;
    private final CollegeRepository collegeRepository;
    private final PasswordEncoder passwordEncoder;

    public StudentRegistrationService(
            UserRepository userRepository,
            StudentRepository studentRepository,
            CollegeRepository collegeRepository,
            PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.studentRepository = studentRepository;
        this.collegeRepository = collegeRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public String registerStudent(
            StudentRegistrationRequest request,
            String adminEmail) {

        String email = request.getEmail().trim().toLowerCase();
        String rollNumber = request.getRollNumber().trim();
        String apaarId = request.getApaarId().trim();

        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("Email already registered.");
        }

        if (studentRepository.existsByRollNumber(rollNumber)) {
            throw new IllegalArgumentException("Roll number already exists.");
        }

        if (studentRepository.existsByApaarId(apaarId)) {
            throw new IllegalArgumentException("APAAR ID already exists.");
        }

        College college = collegeRepository.findByAdmin_Email(adminEmail)
                .orElseThrow(() -> new IllegalArgumentException(
                        "College not found for this administrator."
                ));

        if (!college.isActive()) {
            throw new IllegalArgumentException("College is inactive.");
        }

        if (request.getGraduationYear() < request.getAdmissionYear()) {
            throw new IllegalArgumentException(
                    "Graduation year cannot be before admission year."
            );
        }

        User user = new User();
        user.setFullName(request.getFullName().trim());
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(Role.STUDENT);
        user.setEnabled(true);

        userRepository.save(user);

        Student student = new Student();
        student.setUser(user);
        student.setCollege(college);
        student.setRollNumber(rollNumber);
        student.setApaarId(apaarId);
        student.setDegree(request.getDegree().trim());
        student.setBranch(request.getBranch().trim());
        student.setAdmissionYear(request.getAdmissionYear());
        student.setGraduationYear(request.getGraduationYear());
        student.setDateOfBirth(request.getDateOfBirth());

        studentRepository.save(student);

        return "Student registered successfully.";
    }
}
