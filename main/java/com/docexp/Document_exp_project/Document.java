
package com.docexp.Document_exp_project;

import java.time.LocalDate;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;

@Entity
public class Document {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String documentName;
    private String documentType;
    private LocalDate expiryDate;
    private String status;
    private String fileName;

    public Document() {
    }

    public Long getId() {
        return id;
    }

    public String getDocumentName() {
        return documentName;
    }

    public void setDocumentName(String documentName) {
        this.documentName = documentName;
    }

    public String getDocumentType() {
        return documentType;
    }

    public void setDocumentType(String documentType) {
        this.documentType = documentType;
    }

    public LocalDate getExpiryDate() {
        return expiryDate;
    }

    public void setExpiryDate(LocalDate expiryDate) {
        this.expiryDate = expiryDate;
        updateStatus();
    }

    public String getStatus() {
        updateStatus();
        return status;
    }

    public void setStatus(String status) {
        updateStatus();
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public void updateStatus() {
        if (expiryDate == null) {
            status = "Unknown";
            return;
        }

        LocalDate today = LocalDate.now();

        if (expiryDate.isBefore(today)) {
            status = "Expired";
        } else if (!expiryDate.isAfter(today.plusDays(30))) {
            status = "Expiring Soon";
        } else {
            status = "Active";
        }
    }
}
