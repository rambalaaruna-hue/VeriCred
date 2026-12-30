package com.vericred.service;

import com.vericred.entity.ConsentRequest;
import com.vericred.enums.ConsentStatus;
import com.vericred.repository.ConsentRequestRepository;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Component
public class ConsentReminderScheduler {

    private final ConsentRequestRepository consentRequestRepository;
    private final JavaMailSender mailSender;

    public ConsentReminderScheduler(
            ConsentRequestRepository consentRequestRepository,
            JavaMailSender mailSender) {
        this.consentRequestRepository = consentRequestRepository;
        this.mailSender = mailSender;
    }

    @Scheduled(fixedRate = 86400000)
    @Transactional
    public void sendPendingConsentReminders() {

        LocalDateTime now = LocalDateTime.now();

        for (ConsentRequest request :
                consentRequestRepository.findByStatus(ConsentStatus.PENDING)) {

            if (request.getReminderCount() >= 3) {
                continue;
            }

            LocalDateTime lastReminder = request.getLastReminderAt() != null
                    ? request.getLastReminderAt()
                    : request.getRequestedAt();

            if (lastReminder == null ||
                    lastReminder.plusHours(24).isAfter(now)) {
                continue;
            }

            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(request.getHrCompany().getCompanyEmail());
            message.setSubject("VeriCred - Consent Request Pending");
            message.setText(
                    "Your document access request is still pending.\n\n" +
                            "Certificate ID: " +
                            request.getCertificate().getCertificateId() +
                            "\nPlease wait for the student's decision."
            );

            mailSender.send(message);

            request.setLastReminderAt(now);
            request.setReminderCount(request.getReminderCount() + 1);
        }
    }
}
