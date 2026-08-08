package com.example.requestprocessor.controller;

import com.example.requestprocessor.dto.NotificationRequest;
import com.example.requestprocessor.service.OutboxService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/notifications")
public class NotificationController {

    private final OutboxService outboxService;

    public NotificationController(OutboxService outboxService) {
        this.outboxService = outboxService;
    }

    @PostMapping
    public ResponseEntity<Map<String, String>> sendNotification(@Valid @RequestBody NotificationRequest request) {
        outboxService.saveToOutbox(request);
        return ResponseEntity.ok(Map.of("status", "accepted", "type", request.getType().name()));
    }
}
