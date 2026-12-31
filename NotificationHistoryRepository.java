
package com.docexp.Document_exp_project;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface NotificationHistoryRepository
        extends JpaRepository<NotificationHistory, Long> {

    boolean existsByDocumentIdAndDaysRemainingAndChannel(
            Long documentId,
            Long daysRemaining,
            String channel
    );

    List<NotificationHistory> findByDocumentIdOrderBySentAtDesc(
            Long documentId
    );
}
