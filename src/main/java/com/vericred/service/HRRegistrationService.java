package com.vericred.service;

import com.vericred.dto.HRRegistrationRequest;
import com.vericred.entity.EmailOtp;
import com.vericred.entity.HRCompany;
import com.vericred.entity.User;
import com.vericred.enums.HRStatus;
import com.vericred.enums.Role;
import com.vericred.repository.EmailOtpRepository;
import com.vericred.repository.HRCompanyRepository;
import com.vericred.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Locale;
import java.util.Set;

@Service
public class HRRegistrationService {

    private final UserRepository userRepository;
    private final HRCompanyRepository hrCompanyRepository;
    private final EmailOtpRepository emailOtpRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.hr.test-email:}")
    private String testEmail;

    private static final Set<String> BLOCKED_DOMAINS = Set.of(
            "gmail.com", "yahoo.com", "outlook.com",
            "hotmail.com", "rediffmail.com"
    );

    public HRRegistrationService(
            UserRepository userRepository,
            HRCompanyRepository hrCompanyRepository,
            EmailOtpRepository emailOtpRepository,
            PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.hrCompanyRepository = hrCompanyRepository;
        this.emailOtpRepository = emailOtpRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public String registerHR(HRRegistrationRequest request) {

        String email = request.getCompanyEmail()
                .trim().toLowerCase(Locale.ROOT);

        String domain = email.substring(email.lastIndexOf("@") + 1);

        boolean isTestEmail = testEmail != null
                && !testEmail.isBlank()
                && email.equalsIgnoreCase(testEmail.trim());

        if (BLOCKED_DOMAINS.contains(domain) && !isTestEmail) {
            throw new IllegalArgumentException(
                    "Please use your official company email address.");
        }

        if (userRepository.existsByEmail(email)
                || hrCompanyRepository.existsByCompanyEmail(email)) {
            throw new IllegalArgumentException(
                    "This email is already registered.");
        }

        EmailOtp otpRecord = emailOtpRepository
                .findLatestOtpForRegistration(email)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Please verify your company email first."));

        if (otpRecord.getVerifiedAt() == null
                || !otpRecord.isUsed()
                || otpRecord.isRegistrationConsumed()
                || otpRecord.getExpiresAt().isBefore(LocalDateTime.now())) {

            throw new IllegalArgumentException(
                    "Email verification is invalid, expired, or already used.");
        }

        User user = new User();
        user.setFullName(request.getFullName().trim());
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(Role.HR_RECRUITER);
        user.setEnabled(true);

        userRepository.save(user);

        HRCompany company = new HRCompany();
        company.setUser(user);
        company.setCompanyName(request.getCompanyName().trim());
        company.setCompanyEmail(email);
        company.setWebsite(request.getWebsite());
        company.setRegistrationNumber(request.getRegistrationNumber());
        company.setStatus(HRStatus.PENDING_APPROVAL);

        hrCompanyRepository.save(company);

        otpRecord.setRegistrationConsumed(true);
        emailOtpRepository.save(otpRecord);

        return "HR registration submitted successfully. Await SUPER_ADMIN approval.";
    }
}