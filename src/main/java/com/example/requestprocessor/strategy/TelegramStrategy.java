package com.example.requestprocessor.strategy;

import com.example.requestprocessor.model.NotificationOutbox;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class TelegramStrategy implements NotificationStrategy {

    private final ObjectMapper objectMapper;

    public TelegramStrategy(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public NotificationOutbox prepare(String message) {
        String key = UUID.randomUUID().toString();
        ObjectNode payload = objectMapper.createObjectNode();
        payload.put("type", "TG_MESSAGE");
        payload.put("message", message);
        payload.put("key", key);

        try {
            return new NotificationOutbox("telegram-events", key, objectMapper.writeValueAsString(payload));
        } catch (Exception e) {
            throw new RuntimeException("Failed to serialize TELEGRAM payload", e);
        }
    }
}
