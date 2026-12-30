
package com.vericred.util;

import org.springframework.stereotype.Component;

import java.security.SecureRandom;
import java.time.Year;

@Component
public class CertificateIdGenerator {

    private static final String CHARACTERS =
            "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";

    private static final int ID_LENGTH = 12;

    private final SecureRandom secureRandom = new SecureRandom();

    public String generateCertificateId() {
        StringBuilder id = new StringBuilder();

        id.append("VC-");
        id.append(Year.now().getValue());
        id.append("-");

        for (int i = 0; i < ID_LENGTH; i++) {
            id.append(
                    CHARACTERS.charAt(
                            secureRandom.nextInt(CHARACTERS.length())
                    )
            );
        }

        return id.toString();
    }
}

