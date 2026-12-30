package com.vericred.service;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.nio.file.LinkOption;
import java.util.UUID;

@Service
public class CertificateFileStorageService {

    private final Path storageDirectory =
            Path.of("uploads", "certificates").toAbsolutePath().normalize();

    public CertificateFileStorageService() {
        try {
            Files.createDirectories(storageDirectory);
        } catch (IOException exception) {
            throw new IllegalStateException(
                    "Could not initialize certificate storage", exception
            );
        }
    }

    public String storePdf(MultipartFile file) {

        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Please upload a PDF file");
        }

        if (file.getSize() > 10 * 1024 * 1024) {
            throw new IllegalArgumentException(
                    "PDF file size must not exceed 10 MB"
            );
        }

        String originalName = file.getOriginalFilename();

        if (originalName == null ||
                !originalName.toLowerCase().endsWith(".pdf")) {
            throw new IllegalArgumentException("Only PDF files are allowed");
        }

        try {
            byte[] content = file.getBytes();

            if (content.length < 5 ||
                    content[0] != '%' ||
                    content[1] != 'P' ||
                    content[2] != 'D' ||
                    content[3] != 'F' ||
                    content[4] != '-') {
                throw new IllegalArgumentException(
                        "Uploaded file is not a valid PDF"
                );
            }

            String fileName = UUID.randomUUID() + ".pdf";
            Path target = storageDirectory.resolve(fileName).normalize();

            if (!target.startsWith(storageDirectory)) {
                throw new IllegalArgumentException("Invalid file path");
            }

            Files.write(
                    target,
                    content,
                    StandardOpenOption.CREATE_NEW,
                    StandardOpenOption.WRITE
            );

            return target.toString();

        } catch (IOException exception) {
            throw new IllegalStateException(
                    "Unable to store certificate PDF", exception
            );
        }
    }

    public Path getStoredFile(String storedPath) {

        if (storedPath == null || storedPath.isBlank()) {
            throw new IllegalArgumentException("Invalid document path");
        }

        Path requestedPath = Path.of(storedPath)
                .toAbsolutePath()
                .normalize();

        if (!requestedPath.startsWith(storageDirectory) ||
                requestedPath.equals(storageDirectory) ||
                Files.isSymbolicLink(requestedPath) ||
                !Files.isRegularFile(requestedPath, LinkOption.NOFOLLOW_LINKS) ||
                !Files.isReadable(requestedPath)) {

            throw new IllegalArgumentException("Invalid or inaccessible document");
        }

        return requestedPath;
    }
}