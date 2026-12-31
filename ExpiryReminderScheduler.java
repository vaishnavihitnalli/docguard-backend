
package com.docexp.Document_exp_project;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Arrays;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class ExpiryReminderScheduler {

    private static final Logger logger =
            LoggerFactory.getLogger(ExpiryReminderScheduler.class);

    private static final List<Long> REMINDER_DAYS =
            Arrays.asList(30L, 15L, 7L, 5L, 4L, 3L, 2L, 1L, 0L);

    private final DocumentService documentService;
    private final NotificationHistoryService historyService;

    public ExpiryReminderScheduler(
            DocumentService documentService,
            NotificationHistoryService historyService) {
        this.documentService = documentService;
        this.historyService = historyService;
    }

    @Scheduled(cron = "0 0 9 * * *")
    public void checkDocumentExpiry() {

        LocalDate today = LocalDate.now();
        List<Document> documents = documentService.getAllDocuments();

        logger.info("Starting expiry check for {}", today);

        for (Document document : documents) {

            if (document.getId() == null ||
                    document.getExpiryDate() == null) {
                continue;
            }

            long daysRemaining = ChronoUnit.DAYS.between(
                    today, document.getExpiryDate());

            if (daysRemaining < 0) {
                logger.warn("EXPIRED: {}", document.getDocumentName());
                continue;
            }

            if (!REMINDER_DAYS.contains(daysRemaining)) {
                continue;
            }

            // PENDING is a record awaiting actual notification delivery.
            recordPendingReminder(document, daysRemaining, "GMAIL");
            recordPendingReminder(document, daysRemaining, "SMS");
            recordPendingReminder(document, daysRemaining, "WHATSAPP");
            recordPendingReminder(document, daysRemaining, "VOICE_CALL");
        }

        logger.info("Expiry check completed.");
    }

    private void recordPendingReminder(
            Document document,
            long daysRemaining,
            String channel) {

        if (historyService.alreadyRecorded(
                document.getId(), daysRemaining, channel)) {
            logger.info(
                    "Reminder already recorded: document={}, days={}, channel={}",
                    document.getId(), daysRemaining, channel);
            return;
        }

        historyService.recordAttempt(
                document.getId(),
                daysRemaining,
                channel,
                "PENDING");

        logger.info(
                "PENDING reminder: document={}, days={}, channel={}",
                document.getDocumentName(), daysRemaining, channel);
    }
}
