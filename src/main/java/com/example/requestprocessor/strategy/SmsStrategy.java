package com.example.requestprocessor.strategy;

import com.example.requestprocessor.model.NotificationOutbox;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class SmsStrategy implements NotificationStrategy {

    private final ObjectMapper objectMapper;

    public SmsStrategy(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public NotificationOutbox prepare(String message) {
        String key = UUID.randomUUID().toString();
        ObjectNode payload = objectMapper.createObjectNode();
        payload.put("type", "SMS");
        payload.put("message", message);
        payload.put("key", key);

        try {
            return new NotificationOutbox("sms-events", key, objectMapper.writeValueAsString(payload));
        } catch (Exception e) {
            throw new RuntimeException("Failed to serialize SMS payload", e);
        }
    }
}
