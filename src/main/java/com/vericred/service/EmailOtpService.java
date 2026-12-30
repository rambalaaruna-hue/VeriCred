package com.vericred.service;

import com.vericred.entity.EmailOtp;
import com.vericred.repository.EmailOtpRepository;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;

@Service
public class EmailOtpService {

    private final EmailOtpRepository emailOtpRepository;
    private final PasswordEncoder passwordEncoder;
    private final ObjectProvider<JavaMailSender> mailSenderProvider;

    private final SecureRandom secureRandom = new SecureRandom();

    public EmailOtpService(
            EmailOtpRepository emailOtpRepository,
            PasswordEncoder passwordEncoder,
            ObjectProvider<JavaMailSender> mailSenderProvider) {
        this.emailOtpRepository = emailOtpRepository;
        this.passwordEncoder = passwordEncoder;
        this.mailSenderProvider = mailSenderProvider;
    }

    @Transactional
    public void generateAndSendOtp(String email) {

        JavaMailSender mailSender = mailSenderProvider.getIfAvailable();

        if (mailSender == null) {
            throw new IllegalStateException("Email service is not configured.");
        }

        String otp = String.format("%06d", secureRandom.nextInt(1000000));

        emailOtpRepository.deleteByEmail(email);

        EmailOtp emailOtp = new EmailOtp();
        emailOtp.setEmail(email);
        emailOtp.setOtpHash(passwordEncoder.encode(otp));
        emailOtp.setExpiresAt(LocalDateTime.now().plusMinutes(5));

        emailOtpRepository.save(emailOtp);

        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(email);
        message.setSubject("VeriCred - Email Verification OTP");
        message.setText(
                "Your VeriCred verification OTP is: " + otp
                        + "\n\nThis OTP expires in 5 minutes."
                        + "\nDo not share this OTP with anyone."
        );

        mailSender.send(message);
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