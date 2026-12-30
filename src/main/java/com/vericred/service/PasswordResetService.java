package com.vericred.service;

import com.vericred.entity.User;
import com.vericred.repository.UserRepository;
import com.vericred.dto.PasswordResetRequest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PasswordResetService {

    private final UserRepository userRepository;
    private final EmailOtpService emailOtpService;
    private final PasswordEncoder passwordEncoder;

    public PasswordResetService(
            UserRepository userRepository,
            EmailOtpService emailOtpService,
            PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.emailOtpService = emailOtpService;
        this.passwordEncoder = passwordEncoder;
    }

    public void sendResetOtp(String email) {
        userRepository.findByEmail(email).ifPresent(user ->
                emailOtpService.generateAndSendOtp(email)
        );
    }

    @Transactional
    public void resetPassword(PasswordResetRequest request) {

        emailOtpService.verifyOtp(
                request.getEmail(),
                request.getOtp()
        );

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() ->
                        new IllegalArgumentException("Invalid password reset request."));

        user.setPassword(passwordEncoder.encode(request.getNewPassword()));

        userRepository.save(user);
    }
}