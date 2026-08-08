package com.example.requestprocessor.repository;

import com.example.requestprocessor.model.NotificationOutbox;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface OutboxRepository extends JpaRepository<NotificationOutbox, UUID> {

    List<NotificationOutbox> findBySentFalseOrderByCreatedAtAsc(Pageable pageable);

    @Modifying
    @Query("UPDATE NotificationOutbox o SET o.sent = true WHERE o.id = :id")
    void markAsSent(@Param("id") UUID id);

    @Modifying
    @Query("UPDATE NotificationOutbox o SET o.attempt = o.attempt + 1 WHERE o.id = :id")
    void incrementAttempt(@Param("id") UUID id);
}
