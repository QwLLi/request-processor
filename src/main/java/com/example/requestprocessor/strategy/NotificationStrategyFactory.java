package com.example.requestprocessor.strategy;

import com.example.requestprocessor.model.NotificationType;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Component
public class NotificationStrategyFactory {

    private final List<NotificationStrategy> strategies;
    private final Map<NotificationType, NotificationStrategy> strategyMap = new EnumMap<>(NotificationType.class);

    public NotificationStrategyFactory(List<NotificationStrategy> strategies) {
        this.strategies = strategies;
    }

    @PostConstruct
    public void init() {
        strategyMap.put(NotificationType.SMS, getStrategy(SmsStrategy.class));
        strategyMap.put(NotificationType.EMAIL, getStrategy(EmailStrategy.class));
        strategyMap.put(NotificationType.PUSH, getStrategy(PushStrategy.class));
        strategyMap.put(NotificationType.TG_MESSAGE, getStrategy(TelegramStrategy.class));
    }

    private NotificationStrategy getStrategy(Class<? extends NotificationStrategy> clazz) {
        return strategies.stream()
                .filter(clazz::isInstance)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Strategy not found: " + clazz.getSimpleName()));
    }

    public NotificationStrategy getStrategy(NotificationType type) {
        NotificationStrategy strategy = strategyMap.get(type);
        if (strategy == null) {
            throw new IllegalArgumentException("No strategy found for type: " + type);
        }
        return strategy;
    }
}
