
package com.docexp.Document_exp_project;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.concurrent.TimeUnit;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class OcrService {

    private static final String TESSERACT_EXE =
            "C:\\Program Files\\Tesseract-OCR\\tesseract.exe";

    public String extractText(MultipartFile file) throws IOException {

        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException(
                    "Please select a document image.");
        }

        String originalName = file.getOriginalFilename();

        if (originalName == null) {
            throw new IllegalArgumentException(
                    "Invalid document filename.");
        }

        String lowerName = originalName.toLowerCase();

        String extension;

        if (lowerName.endsWith(".png")) {
            extension = ".png";
        } else if (lowerName.endsWith(".jpg")
                || lowerName.endsWith(".jpeg")) {
            extension = ".jpg";
        } else {
            throw new IllegalArgumentException(
                    "Please upload a PNG or JPG image.");
        }

        File inputFile = File.createTempFile(
                "document-ocr-", extension);

        File outputBase = File.createTempFile(
                "document-text-", "");

        File outputFile = new File(
                outputBase.getAbsolutePath() + ".txt");

        Process process = null;

        try {
            Files.copy(
                    file.getInputStream(),
                    inputFile.toPath(),
                    StandardCopyOption.REPLACE_EXISTING);

            ProcessBuilder builder = new ProcessBuilder(
                    TESSERACT_EXE,
                    inputFile.getAbsolutePath(),
                    outputBase.getAbsolutePath(),
                    "-l", "eng");

            builder.redirectErrorStream(true);

            process = builder.start();

            StringBuilder processOutput = new StringBuilder();

            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(
                            process.getInputStream(),
                            StandardCharsets.UTF_8))) {

                String line;

                while ((line = reader.readLine()) != null) {
                    processOutput.append(line).append('\n');
                }
            }

            boolean finished;

            try {
                finished = process.waitFor(
                        60, TimeUnit.SECONDS);
            } catch (InterruptedException e) {
                process.destroyForcibly();
                Thread.currentThread().interrupt();

                throw new IOException(
                        "OCR processing was interrupted.", e);
            }

            if (!finished) {
                process.destroyForcibly();

                throw new IOException(
                        "OCR timed out. Please try a smaller image.");
            }

            if (process.exitValue() != 0) {
                throw new IOException(
                        "Tesseract OCR failed: "
                                + processOutput);
            }

            if (!outputFile.isFile()) {
                throw new IOException(
                        "OCR did not generate an output file.");
            }

            String extractedText = new String(
                    Files.readAllBytes(outputFile.toPath()),
                    StandardCharsets.UTF_8).trim();

            if (extractedText.isEmpty()) {
                return "No text detected. Please upload a clearer image.";
            }

            return extractedText;

        } finally {
            if (process != null && process.isAlive()) {
                process.destroyForcibly();
            }

            inputFile.delete();
            outputBase.delete();
            outputFile.delete();
        }
    }
}
