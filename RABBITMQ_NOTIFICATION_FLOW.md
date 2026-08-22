# SkillSync RabbitMQ Notification Flow

## Runtime flow

1. A learner books a session through the API Gateway.
2. `session-review-service` validates the mentor and saves the session in PostgreSQL.
3. `session-review-service` publishes a `SessionCreatedEvent` to the durable exchange `skillsync.session.exchange` using routing key `session.created`.
4. `notification-service` owns the consumer queue `skillsync.notification.session.created.queue` and consumes the event asynchronously.
5. `notification-service` creates persistent learner and mentor notifications in `skillsync_notification` PostgreSQL database.
6. Clients can retrieve their notifications through `GET /api/notifications/me`.
7. Failed messages are routed to the notification dead-letter exchange/queue instead of being endlessly requeued.

## Important architecture rule

`session-review-service` is a producer only. It no longer contains a RabbitMQ consumer or notification business logic.

`notification-service` is the consumer and owns notification processing.
