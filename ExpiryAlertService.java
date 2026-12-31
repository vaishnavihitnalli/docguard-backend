
package com.docexp.Document_exp_project;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Arrays;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
public class ExpiryAlertService {

    private final DocumentRepository documentRepository;
    private final EmailService emailService;

    @Value("${app.alert.recipient}")
    private String recipientEmail;

    private static final List<Long> REMINDER_DAYS =
            Arrays.asList(30L, 15L, 7L, 5L, 4L, 3L, 2L, 1L, 0L);

    public ExpiryAlertService(
            DocumentRepository documentRepository,
            EmailService emailService) {
        this.documentRepository = documentRepository;
        this.emailService = emailService;
    }

    // Check document expiry every day at 9:00 AM.
    @Scheduled(cron = "0 * * * * *")
    public void checkDocumentExpiry() {

        LocalDate today = LocalDate.now();

        System.out.println("Starting document expiry alert check: " + today);

        List<Document> documents = documentRepository.findAll();

        for (Document document : documents) {

            LocalDate expiryDate = document.getExpiryDate();

            if (expiryDate == null) {
                continue;
            }

            long daysRemaining =
                    ChronoUnit.DAYS.between(today, expiryDate);

            String alertMessage = null;

            if (daysRemaining < 0) {
                alertMessage = "EXPIRED " +
                        Math.abs(daysRemaining) + " day(s) ago.";
            } else if (REMINDER_DAYS.contains(daysRemaining)) {
                if (daysRemaining == 0) {
                    alertMessage = "This document expires today.";
                } else {
                    alertMessage = "This document expires in " +
                            daysRemaining + " day(s).";
                }
            }

            if (alertMessage != null) {
                try {
                    emailService.sendExpiryAlert(
                            recipientEmail,
                            document.getDocumentName(),
                            alertMessage
                    );

                    System.out.println(
                            "Email sent for: " + document.getDocumentName()
                    );

                } catch (Exception e) {
                    System.err.println(
                            "Failed to send email for "
                            + document.getDocumentName()
                            + ": " + e.getMessage()
                    );
                }
            }
        }

        System.out.println("Document expiry alert check completed.");
    }
}
