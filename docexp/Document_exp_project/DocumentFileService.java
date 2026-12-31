
package com.docexp.Document_exp_project;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class DocumentFileService {

    private final Path uploadDirectory =
            Paths.get("uploads").toAbsolutePath().normalize();

    public String saveFile(MultipartFile file) throws IOException {

        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Please select a file.");
        }

        String originalName = file.getOriginalFilename();

        if (originalName == null || originalName.trim().isEmpty()) {
            throw new IllegalArgumentException("Invalid file name.");
        }

        String extension = originalName.substring(
                originalName.lastIndexOf('.') + 1
        ).toLowerCase();

        if (!extension.matches("jpg|jpeg|png|pdf")) {
            throw new IllegalArgumentException(
                    "Only JPG, JPEG, PNG and PDF files are allowed."
            );
        }

        Files.createDirectories(uploadDirectory);

        String storedName = UUID.randomUUID() + "." + extension;
        Path destination = uploadDirectory.resolve(storedName).normalize();

        if (!destination.getParent().equals(uploadDirectory)) {
            throw new IllegalArgumentException("Invalid file path.");
        }

        try (InputStream input = file.getInputStream()) {
            Files.copy(
                    input,
                    destination,
                    StandardCopyOption.REPLACE_EXISTING
            );
        }

        return destination.toString();
    }
}
