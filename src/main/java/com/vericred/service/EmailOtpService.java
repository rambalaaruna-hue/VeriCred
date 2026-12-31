package com.vericred.service;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.vericred.entity.EmailOtp;
import com.vericred.repository.EmailOtpRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Map;

@Service
public class EmailOtpService {

    private final EmailOtpRepository emailOtpRepository;
    private final PasswordEncoder passwordEncoder;
    private final RestClient restClient = RestClient.create();

    @Value("${google.script.url}")
    private String scriptUrl;

    @Value("${google.script.api-key}")
    private String apiKey;

    private final SecureRandom secureRandom = new SecureRandom();

    public EmailOtpService(
            EmailOtpRepository emailOtpRepository,
            PasswordEncoder passwordEncoder) {
        this.emailOtpRepository = emailOtpRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public void generateAndSendOtp(String email) {

        String otp = String.format("%06d",
                secureRandom.nextInt(1000000));

        EmailOtp emailOtp = new EmailOtp();
        emailOtpRepository.deleteByEmail(email);

        emailOtp.setEmail(email);
        emailOtp.setOtpHash(passwordEncoder.encode(otp));
        emailOtp.setExpiresAt(LocalDateTime.now().plusMinutes(5));

        emailOtpRepository.save(emailOtp);

        Map<?, ?> response = restClient.post()
                .uri(scriptUrl)
                .body(Map.of(
                        "apiKey", apiKey,
                        "email", email,
                        "otp", otp
                ))
                .retrieve()
                .body(Map.class);

        if (response == null ||
                !Boolean.TRUE.equals(response.get("success"))) {
            throw new IllegalStateException(
                    "Unable to send OTP email.");
        }
    }

    @Transactional(noRollbackFor = IllegalArgumentException.class)
    public boolean verifyOtp(String email, String otp) {

        EmailOtp emailOtp = emailOtpRepository
                .findTopByEmailAndUsedFalseOrderByCreatedAtDesc(email)
                .orElseThrow(() ->
                        new IllegalArgumentException("OTP not found."));

        if (emailOtp.getAttempts() >= 5) {
            throw new IllegalArgumentException(
                    "Maximum OTP attempts exceeded.");
        }

        if (LocalDateTime.now().isAfter(emailOtp.getExpiresAt())) {
            emailOtp.setUsed(true);
            emailOtpRepository.save(emailOtp);
            throw new IllegalArgumentException("OTP has expired.");
        }

        emailOtp.setAttempts(emailOtp.getAttempts() + 1);

        if (otp == null || !passwordEncoder.matches(
                otp, emailOtp.getOtpHash())) {
            emailOtpRepository.save(emailOtp);
            throw new IllegalArgumentException("Invalid OTP.");
        }

        emailOtp.setUsed(true);
        emailOtp.setVerifiedAt(LocalDateTime.now());
        emailOtpRepository.save(emailOtp);

        return true;
    }
}