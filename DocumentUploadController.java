
package com.docexp.Document_exp_project;

import java.io.IOException;
import java.time.LocalDate;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class DocumentUploadController {

    private final DocumentService documentService;
    private final DocumentFileService documentFileService;
    private final OcrService ocrService;

    public DocumentUploadController(
            DocumentService documentService,
            DocumentFileService documentFileService,
            OcrService ocrService) {

        this.documentService = documentService;
        this.documentFileService = documentFileService;
        this.ocrService = ocrService;
    }

    @PostMapping("/documents/upload")
    public String uploadDocument(
            @RequestParam("documentName") String documentName,
            @RequestParam("documentType") String documentType,
            @RequestParam("expiryDate") String expiryDate,
            @RequestParam("file") MultipartFile file,
            Model model,
            RedirectAttributes redirectAttributes) {

        try {
            if (documentName == null || documentName.trim().isEmpty()
                    || documentType == null || documentType.trim().isEmpty()
                    || expiryDate == null || expiryDate.trim().isEmpty()) {

                throw new IllegalArgumentException(
                        "Please complete all document details.");
            }

            LocalDate parsedExpiryDate = LocalDate.parse(expiryDate);

            // Save the uploaded file.
            String savedFilePath = documentFileService.saveFile(file);

            // Run OCR on supported image files.
            String originalFilename = file.getOriginalFilename();
            String extractedText = "";

            if (originalFilename != null) {
                String lowerName = originalFilename.toLowerCase();

                if (lowerName.endsWith(".jpg")
                        || lowerName.endsWith(".jpeg")
                        || lowerName.endsWith(".png")) {

                    extractedText = ocrService.extractText(file);
                }
            }

            // Save document details to MySQL.
            Document document = new Document();
            document.setDocumentName(documentName.trim());
            document.setDocumentType(documentType.trim());
            document.setExpiryDate(parsedExpiryDate);
            document.setStatus("Active");

            // Store the saved file path/name if your entity supports it.
            document.setFileName(
                    java.nio.file.Paths.get(savedFilePath)
                            .getFileName().toString());

            documentService.saveDocument(document);

            if (!extractedText.isEmpty()) {
                redirectAttributes.addFlashAttribute(
                        "successMessage",
                        "Document uploaded and saved. OCR extracted text successfully.");
                redirectAttributes.addFlashAttribute(
                        "extractedText", extractedText);
            } else {
                redirectAttributes.addFlashAttribute(
                        "successMessage",
                        "Document uploaded and saved successfully. OCR was skipped for PDFs.");
            }

            return "redirect:/";

        } catch (IllegalArgumentException | IOException e) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage", e.getMessage());
            return "redirect:/";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Unable to upload document. Please check the application logs.");
            return "redirect:/";
        }
    }
}
