package com.skillsync.notification.messaging;

import com.skillsync.notification.config.RabbitMQConfig;
import com.skillsync.notification.service.NotificationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class SessionEventConsumer {

	private static final Logger log = LoggerFactory.getLogger(SessionEventConsumer.class);

	private final NotificationService notificationService;

	public SessionEventConsumer(NotificationService notificationService) {

		this.notificationService = notificationService;
	}

	@RabbitListener(queues = RabbitMQConfig.QUEUE, containerFactory = "dlqListenerFactory")
	public void consume(SessionEvent event) {

		log.info("Received session event: type={}, eventId={}, sessionId={}", event.getEventType(), event.getEventId(),
				event.getSessionId());

		switch (event.getEventType()) {

		case "SESSION_CREATED":
			notificationService.handleSessionCreated(event);
			break;

		case "SESSION_ACCEPTED":
			notificationService.handleSessionAccepted(event);
			break;

		case "SESSION_REJECTED":
			notificationService.handleSessionRejected(event);
			break;

		case "SESSION_COMPLETED":
			notificationService.handleSessionCompleted(event);
			break;

		case "SESSION_CANCELLED":
			notificationService.handleSessionCancelled(event);
			break;

		default:
			throw new IllegalArgumentException("Unknown event type: " + event.getEventType());
		}
	}
}