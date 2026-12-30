
package com.vericred.service;

import com.vericred.dto.CollegeAdminRegistrationRequest;
import com.vericred.entity.College;
import com.vericred.entity.User;
import com.vericred.enums.Role;
import com.vericred.repository.CollegeRepository;
import com.vericred.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CollegeAdminService {

    private final UserRepository userRepository;
    private final CollegeRepository collegeRepository;
    private final PasswordEncoder passwordEncoder;

    public CollegeAdminService(
            UserRepository userRepository,
            CollegeRepository collegeRepository,
            PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.collegeRepository = collegeRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public String registerCollegeAdmin(CollegeAdminRegistrationRequest request) {

        String email = request.getEmail().trim().toLowerCase();
        String collegeCode = request.getCollegeCode().trim().toUpperCase();

        if (userRepository.existsByEmail(email)
                || collegeRepository.existsByCollegeCode(collegeCode)) {
            throw new IllegalArgumentException(
                    "Email or college code is already registered."
            );
        }

        User user = new User();
        user.setFullName(request.getFullName().trim());
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(Role.COLLEGE_ADMIN);
        user.setEnabled(true);

        userRepository.save(user);

        College college = new College();
        college.setCollegeName(request.getCollegeName().trim());
        college.setCollegeCode(collegeCode);
        college.setUniversityName(request.getUniversityName().trim());
        college.setAddress(request.getAddress().trim());
        college.setAdmin(user);
        college.setActive(true);

        collegeRepository.save(college);

        return "College and College Admin registered successfully.";
    }
}
