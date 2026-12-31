
package com.docexp.Document_exp_project;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class NotificationHistoryService {

    private final NotificationHistoryRepository repository;

    public NotificationHistoryService(
            NotificationHistoryRepository repository) {
        this.repository = repository;
    }

    public boolean alreadyRecorded(
            Long documentId,
            Long daysRemaining,
            String channel) {

        return repository
                .existsByDocumentIdAndDaysRemainingAndChannel(
                        documentId,
                        daysRemaining,
                        channel
                );
    }

    @Transactional
    public NotificationHistory recordAttempt(
            Long documentId,
            Long daysRemaining,
            String channel,
            String status) {

        NotificationHistory history = new NotificationHistory();

        history.setDocumentId(documentId);
        history.setDaysRemaining(daysRemaining);
        history.setChannel(channel);
        history.setStatus(status);
        history.setSentAt(LocalDateTime.now());

        return repository.save(history);
    }

    public List<NotificationHistory> getHistory(Long documentId) {
        return repository.findByDocumentIdOrderBySentAtDesc(documentId);
    }
}
