package com.vericred.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

@Service
public class DocumentHashService {

    @Value("${document.hash-salt:VeriCredDevelopmentSalt2026}")
    private String secretSalt;

    public String generateHash(String documentData) {
        return generateHash(documentData.getBytes(StandardCharsets.UTF_8));
    }

    public String generateHash(byte[] documentData) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");

            byte[] saltBytes = secretSalt.getBytes(StandardCharsets.UTF_8);
            byte[] securedData = new byte[saltBytes.length + 1 + documentData.length];

            System.arraycopy(saltBytes, 0, securedData, 0, saltBytes.length);
            securedData[saltBytes.length] = '|';
            System.arraycopy(documentData, 0, securedData, saltBytes.length + 1,
                    documentData.length);

            return HexFormat.of().formatHex(digest.digest(securedData));

        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException(
                    "SHA-256 algorithm is unavailable", exception
            );
        }
    }

    public boolean verifyHash(String documentData, String expectedHash) {
        return verifyHash(
                documentData.getBytes(StandardCharsets.UTF_8), expectedHash
        );
    }

    public boolean verifyHash(byte[] documentData, String expectedHash) {
        String actualHash = generateHash(documentData);

        return MessageDigest.isEqual(
                actualHash.getBytes(StandardCharsets.UTF_8),
                expectedHash.getBytes(StandardCharsets.UTF_8)
        );
    }
}