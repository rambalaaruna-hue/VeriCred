
package com.vericred.service;

import java.nio.file.Files;
import java.nio.file.Path;
import java.io.IOException;
import com.vericred.dto.CertificateIssueRequest;
import com.vericred.entity.Certificate;
import com.vericred.entity.Student;
import com.vericred.enums.CertificateStatus;
import com.vericred.repository.CertificateRepository;
import com.vericred.repository.StudentRepository;
import com.vericred.util.CertificateIdGenerator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
public class CertificateIssuanceService {

    private final CertificateRepository certificateRepository;
    private final StudentRepository studentRepository;
    private final CertificateFileStorageService fileStorageService;
    private final PdfValidationService pdfValidationService;
    private final DocumentHashService documentHashService;
    private final QrCodeService qrCodeService;
    private final CertificateIdGenerator idGenerator;

    public CertificateIssuanceService(
            CertificateRepository certificateRepository,
            StudentRepository studentRepository,
            CertificateFileStorageService fileStorageService,
            PdfValidationService pdfValidationService,
            DocumentHashService documentHashService,
            QrCodeService qrCodeService,
            CertificateIdGenerator idGenerator) {

        this.certificateRepository = certificateRepository;
        this.studentRepository = studentRepository;
        this.fileStorageService = fileStorageService;
        this.pdfValidationService = pdfValidationService;
        this.documentHashService = documentHashService;
        this.qrCodeService = qrCodeService;
        this.idGenerator = idGenerator;
    }

    @Transactional
    public Certificate issueCertificate(
            CertificateIssueRequest request,
            MultipartFile pdfFile,
            String adminEmail) {

        Student student = studentRepository
                .findByRollNumber(request.getRollNumber())
                .orElseThrow(() ->
                        new IllegalArgumentException("Student not found"));

        if (student.getCollege().getAdmin() == null ||
                !student.getCollege().getAdmin().getEmail()
                        .equalsIgnoreCase(adminEmail)) {
            throw new IllegalArgumentException(
                    "You cannot issue documents for this student");
        }

        if (!request.getGraduationYear().equals(
                student.getGraduationYear())) {
            throw new IllegalArgumentException(
                    "Graduation year does not match student record");
        }

        String filePath = fileStorageService.storePdf(pdfFile);

        String extractedText =
                pdfValidationService.extractText(filePath);

        String certificateId;

        do {
            certificateId = idGenerator.generateCertificateId();
        } while (certificateRepository.existsByCertificateId(certificateId));

        String hash;

        try {
            hash = documentHashService.generateHash(
                    Files.readAllBytes(Path.of(filePath))
            );
        } catch (IOException e) {
            throw new IllegalStateException("Unable to read certificate PDF", e);
        }

        if (certificateRepository.existsBySha256Hash(hash)) {
            throw new IllegalArgumentException(
                    "This document has already been issued"
            );
        }

        String qrPath = qrCodeService.generateQrCode(
                certificateId,
                "uploads/qr-codes"
        );

        Certificate certificate = new Certificate();

        certificate.setCertificateId(certificateId);
        certificate.setStudent(student);
        certificate.setDocumentType(request.getDocumentType());
        certificate.setDegree(request.getDegree());
        certificate.setBranch(request.getBranch());
        certificate.setGraduationYear(request.getGraduationYear());
        certificate.setSemester(
                request.getSemester() == null ? null : request.getSemester().toString()
        );

        certificate.setCgpa(
                request.getCgpa() == null ? null : request.getCgpa().doubleValue()
        );
        certificate.setDocumentFilePath(filePath);
        certificate.setSha256Hash(hash);
        certificate.setQrCodePath(qrPath);
        certificate.setStatus(CertificateStatus.ACTIVE);

        return certificateRepository.save(certificate);
    }
}
