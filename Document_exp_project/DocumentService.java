
package com.docexp.Document_exp_project;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DocumentService {

    private final DocumentRepository documentRepository;

    public DocumentService(DocumentRepository documentRepository) {
        this.documentRepository = documentRepository;
    }

    public Document saveDocument(Document document) {
        document.updateStatus();
        return documentRepository.save(document);
    }

    public List<Document> getAllDocuments() {
        List<Document> documents = documentRepository.findAll();

        documents.forEach(Document::updateStatus);

        return documents;
    }

    public void deleteDocument(Long id) {
        documentRepository.deleteById(id);
    }

    public List<Document> getExpiringDocuments() {
        LocalDate today = LocalDate.now();
        LocalDate deadline = today.plusDays(30);

        return getAllDocuments().stream()
                .filter(document -> document.getExpiryDate() != null)
                .filter(document ->
                        !document.getExpiryDate().isBefore(today)
                        && !document.getExpiryDate().isAfter(deadline))
                .collect(Collectors.toList());
    }

    public List<Document> getExpiredDocuments() {
        LocalDate today = LocalDate.now();

        return getAllDocuments().stream()
                .filter(document -> document.getExpiryDate() != null)
                .filter(document ->
                        document.getExpiryDate().isBefore(today))
                .collect(Collectors.toList());
    }
}
