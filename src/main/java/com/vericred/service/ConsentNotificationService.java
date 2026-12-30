package com.vericred.service;

import com.vericred.entity.ConsentRequest;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class ConsentNotificationService {

    private final JavaMailSender mailSender;

    public ConsentNotificationService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void notifyStudentOfNewRequest(ConsentRequest request) {
        send(
                request.getStudent().getUser().getEmail(),
                "VeriCred - New Document Access Request",
                "Hello " + request.getStudent().getUser().getFullName() +
                        ",\n\n" + request.getHrCompany().getCompanyName() +
                        " has requested access to your academic document.\n\n" +
                        "Certificate ID: " +
                        request.getCertificate().getCertificateId() +
                        "\nPlease log in to VeriCred to approve or reject the request."
        );
    }

    public void notifyHROfDecision(ConsentRequest request, String decision) {
        send(
                request.getHrCompany().getCompanyEmail(),
                "VeriCred - Consent Request " + decision,
                "Your document access request has been " + decision + ".\n\n" +
                        "Certificate ID: " +
                        request.getCertificate().getCertificateId()
        );
    }

    public void notifyHROfRevocation(ConsentRequest request) {
        send(
                request.getHrCompany().getCompanyEmail(),
                "VeriCred - Document Access Revoked",
                "The student has revoked your access to certificate " +
                        request.getCertificate().getCertificateId() + "."
        );
    }

    private void send(String recipient, String subject, String body) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(recipient);
        message.setSubject(subject);
        message.setText(body);
        mailSender.send(message);
    }
}
