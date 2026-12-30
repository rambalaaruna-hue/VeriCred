
package com.vericred.service;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import org.springframework.stereotype.Service;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

@Service
public class QrCodeService {

    public String generateQrCode(String certificateId, String directory) {
        try {
            Path folder = Path.of(directory);
            Files.createDirectories(folder);

            String verificationUrl =
                    "http://localhost:8080/api/public/verify/" + certificateId;

            BitMatrix matrix = new MultiFormatWriter().encode(
                    verificationUrl,
                    BarcodeFormat.QR_CODE,
                    300,
                    300,
                    Map.of(EncodeHintType.MARGIN, 1)
            );

            Path filePath = folder.resolve(certificateId + ".png");

            MatrixToImageWriter.writeToPath(
                    matrix,
                    "PNG",
                    filePath
            );

            return filePath.toString();

        } catch (Exception exception) {
            throw new IllegalStateException(
                    "Unable to generate certificate QR code", exception
            );
        }
    }
}

