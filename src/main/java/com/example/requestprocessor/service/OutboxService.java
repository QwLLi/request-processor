package com.example.requestprocessor.service;

import com.example.requestprocessor.dto.NotificationRequest;
import com.example.requestprocessor.model.NotificationOutbox;
import com.example.requestprocessor.model.NotificationType;
import com.example.requestprocessor.repository.OutboxRepository;
import com.example.requestprocessor.strategy.NotificationStrategyFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OutboxService {

    private static final Logger log = LoggerFactory.getLogger(OutboxService.class);

    private final OutboxRepository outboxRepository;
    private final NotificationStrategyFactory strategyFactory;

    public OutboxService(OutboxRepository outboxRepository, NotificationStrategyFactory strategyFactory) {
        this.outboxRepository = outboxRepository;
        this.strategyFactory = strategyFactory;
    }

    @Transactional
    public void saveToOutbox(NotificationType type, String message) {
        var strategy = strategyFactory.getStrategy(type);
        NotificationOutbox outbox = strategy.prepare(message);
        outboxRepository.save(outbox);
        log.info("Подготовлено сообщение для отправки. Key: {}, Payload: {}, topic: {}",
                outbox.getKey(), outbox.getValue(), outbox.getTopic());
    }

    @Transactional
    public void saveToOutbox(NotificationRequest request) {
        saveToOutbox(request.getType(), request.getMessage());
    }
}
