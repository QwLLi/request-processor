package com.example.requestprocessor.service;

import com.example.requestprocessor.model.NotificationOutbox;
import com.example.requestprocessor.repository.OutboxRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@Component
public class OutboxScheduler {

    private static final Logger log = LoggerFactory.getLogger(OutboxScheduler.class);

    private final OutboxRepository outboxRepository;
    private final KafkaTemplate<String, String> kafkaTemplate;

    @Value("${outbox.batch-size}")
    private int batchSize;

    public OutboxScheduler(OutboxRepository outboxRepository, KafkaTemplate<String, String> kafkaTemplate) {
        this.outboxRepository = outboxRepository;
        this.kafkaTemplate = kafkaTemplate;
    }

    @Transactional
    @Scheduled(fixedDelayString = "${outbox.delay-ms}")
    public void processOutbox() {
        Pageable pageable = PageRequest.of(0, batchSize);
        List<NotificationOutbox> messages = outboxRepository.findBySentFalseOrderByCreatedAtAsc(pageable);

        if (messages.isEmpty()) {
            return;
        }

        log.info("Отправка {} сообщений из outbox", messages.size());

        for (NotificationOutbox msg : messages) {
            try {
                CompletableFuture<SendResult<String, String>> future =
                        kafkaTemplate.send(msg.getTopic(), msg.getKey(), msg.getValue());
                SendResult<String, String> result = future.get();
                outboxRepository.markAsSent(msg.getId());
                log.info("Сообщение отправлено в Kafka. topic={}, key={}, partition={}",
                        msg.getTopic(), msg.getKey(), result.getRecordMetadata().partition());
            } catch (Exception e) {
                outboxRepository.incrementAttempt(msg.getId());
                log.error("Ошибка отправки сообщения в Kafka. topic={}, key={}, attempt={}",
                        msg.getTopic(), msg.getKey(), msg.getAttempt() + 1, e);
            }
        }
    }
}
