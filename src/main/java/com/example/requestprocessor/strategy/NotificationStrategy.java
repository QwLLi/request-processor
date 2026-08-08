package com.example.requestprocessor.strategy;

import com.example.requestprocessor.model.NotificationOutbox;

public interface NotificationStrategy {
    NotificationOutbox prepare(String message);
}
