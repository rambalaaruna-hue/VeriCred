package com.vericred.service;

import net.sourceforge.tess4j.Tesseract;
import net.sourceforge.tess4j.TesseractException;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.rendering.PDFRenderer;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

@Service
public class PdfValidationService {

    @Value("${ocr.tesseract.datapath:C:/Program Files/Tesseract-OCR/tessdata}")
    private String tessDataPath;

    public String extractText(String filePath) {

        File file = new File(filePath);

        if (!file.exists() || !file.isFile()) {
            throw new IllegalArgumentException("PDF file not found");
        }

        try (PDDocument document = Loader.loadPDF(file)) {

            if (document.isEncrypted()) {
                throw new IllegalArgumentException(
                        "Encrypted PDFs are not supported");
            }

            String text = new PDFTextStripper().getText(document);

            if (text != null && !text.isBlank()) {
                return text.trim();
            }

            return extractTextUsingOCR(document);

        } catch (IOException e) {
            throw new IllegalArgumentException(
                    "Invalid or corrupted PDF document", e);
        }
    }

    private String extractTextUsingOCR(PDDocument document) {

        Tesseract tesseract = new Tesseract();
        tesseract.setDatapath(tessDataPath);
        tesseract.setLanguage("eng");

        PDFRenderer renderer = new PDFRenderer(document);
        StringBuilder result = new StringBuilder();

        try {
            for (int page = 0; page < document.getNumberOfPages(); page++) {

                BufferedImage image =
                        renderer.renderImageWithDPI(page, 300);

                String pageText = tesseract.doOCR(image);

                if (pageText != null && !pageText.isBlank()) {
                    result.append(pageText).append("\n");
                }
            }

        } catch (IOException | TesseractException e) {
            throw new IllegalArgumentException("OCR processing failed", e);
        }

        if (result.toString().isBlank()) {
            throw new IllegalArgumentException(
                    "No readable text found in PDF");
        }

        return result.toString().trim();
    }
}