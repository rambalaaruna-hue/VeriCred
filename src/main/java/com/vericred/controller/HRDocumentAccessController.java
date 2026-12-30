package com.vericred.controller;

import com.vericred.entity.Certificate;
import com.vericred.service.CertificateFileStorageService;
import com.vericred.service.HRDocumentAccessService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.nio.file.Path;

@RestController
@RequestMapping("/api/hr/documents")
@PreAuthorize("hasRole('HR_RECRUITER')")
public class HRDocumentAccessController {

    private final HRDocumentAccessService accessService;
    private final CertificateFileStorageService storageService;

    public HRDocumentAccessController(
            HRDocumentAccessService accessService,
            CertificateFileStorageService storageService) {
        this.accessService = accessService;
        this.storageService = storageService;
    }

    @GetMapping("/{certificateId}/view")
    public ResponseEntity<Resource> viewDocument(
            @PathVariable String certificateId,
            Authentication authentication,
            HttpServletRequest httpRequest) {

        Certificate certificate = accessService.accessDocument(
                certificateId,
                authentication.getName(),
                "VIEW",
                httpRequest.getRemoteAddr()
        );

        Path filePath = storageService.getStoredFile(
                certificate.getDocumentFilePath()
        );

        Resource resource = new FileSystemResource(filePath);

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "inline; filename=\"certificate.pdf\""
                )
                .body(resource);
    }

    @GetMapping("/{certificateId}/download")
    public ResponseEntity<Resource> downloadDocument(
            @PathVariable String certificateId,
            Authentication authentication,
            HttpServletRequest httpRequest) {

        Certificate certificate = accessService.accessDocument(
                certificateId,
                authentication.getName(),
                "DOWNLOAD",
                httpRequest.getRemoteAddr()
        );

        Path filePath = storageService.getStoredFile(
                certificate.getDocumentFilePath()
        );

        Resource resource = new FileSystemResource(filePath);

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"certificate.pdf\""
                )
                .body(resource);
    }
}