package com.skillsync.notification.messaging;

import com.skillsync.notification.config.RabbitMQConfig;
import com.skillsync.notification.service.NotificationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class SessionCreatedEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(SessionCreatedEventConsumer.class);
    private final NotificationService notificationService;

    public SessionCreatedEventConsumer(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @RabbitListener(queues = RabbitMQConfig.QUEUE)
    public void consume(SessionCreatedEvent event) {
        log.info("Received session.created event: eventId={}, sessionId={}",
                event.getEventId(), event.getSessionId());
        notificationService.handleSessionCreated(event);
        log.info("Session notification processing completed: sessionId={}", event.getSessionId());
    }
}
