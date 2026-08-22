package com.skillsync.session.messaging;

import com.skillsync.session.config.RabbitMQConfig;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Component
public class SessionEventProducer {

    private final RabbitTemplate rabbitTemplate;

    public SessionEventProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }


    public void publishSessionCreated(SessionEvent event) {

        rabbitTemplate.convertAndSend(
                RabbitMQConfig.EXCHANGE,
                RabbitMQConfig.SESSION_CREATED,
                event
        );
    }


    public void publishSessionAccepted(SessionEvent event) {

        rabbitTemplate.convertAndSend(
                RabbitMQConfig.EXCHANGE,
                RabbitMQConfig.SESSION_ACCEPTED,
                event
        );
    }


    public void publishSessionRejected(SessionEvent event) {

        rabbitTemplate.convertAndSend(
                RabbitMQConfig.EXCHANGE,
                RabbitMQConfig.SESSION_REJECTED,
                event
        );
    }


    public void publishSessionCompleted(SessionEvent event) {

        rabbitTemplate.convertAndSend(
                RabbitMQConfig.EXCHANGE,
                RabbitMQConfig.SESSION_COMPLETED,
                event
        );
    }


    public void publishSessionCancelled(SessionEvent event) {

        rabbitTemplate.convertAndSend(
                RabbitMQConfig.EXCHANGE,
                RabbitMQConfig.SESSION_CANCELLED,
                event
        );
    }
}