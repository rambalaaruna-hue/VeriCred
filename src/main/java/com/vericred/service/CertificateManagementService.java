
package com.vericred.service;

import com.vericred.entity.Certificate;
import com.vericred.enums.CertificateStatus;
import com.vericred.repository.CertificateRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CertificateManagementService {

    private final CertificateRepository certificateRepository;

    public CertificateManagementService(
            CertificateRepository certificateRepository) {
        this.certificateRepository = certificateRepository;
    }

    @Transactional
    public Certificate revokeCertificate(
            String certificateId,
            String adminEmail) {

        Certificate certificate = certificateRepository
                .findByCertificateId(certificateId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Certificate not found"));

        if (certificate.getStudent().getCollege().getAdmin() == null ||
                !certificate.getStudent().getCollege().getAdmin()
                        .getEmail().equalsIgnoreCase(adminEmail)) {
            throw new IllegalArgumentException(
                    "You cannot revoke this certificate");
        }

        if (certificate.getStatus() == CertificateStatus.REVOKED) {
            throw new IllegalStateException(
                    "Certificate is already revoked");
        }

        certificate.setStatus(CertificateStatus.REVOKED);

        return certificateRepository.save(certificate);
    }
}
