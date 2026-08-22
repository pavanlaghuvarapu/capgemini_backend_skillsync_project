package com.skillsync.notification.config;

import java.util.Map;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.support.converter.DefaultJackson2JavaTypeMapper;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String EXCHANGE =
            "skillsync.session.exchange";

    public static final String QUEUE =
            "skillsync.notification.session.queue";

    public static final String SESSION_CREATED =
            "session.created";

    public static final String SESSION_ACCEPTED =
            "session.accepted";

    public static final String SESSION_REJECTED =
            "session.rejected";

    public static final String SESSION_COMPLETED =
            "session.completed";

    public static final String SESSION_CANCELLED =
            "session.cancelled";

    public static final String DLX =
            "skillsync.session.dlx";

    public static final String DLQ =
            "skillsync.notification.session.dlq";

    public static final String DLQ_ROUTING_KEY =
            "notification.dlq";

    @Bean
    public DirectExchange sessionExchange() {
        return new DirectExchange(EXCHANGE, true, false);
    }

    @Bean
    public Queue notificationQueue() {
        return new Queue(QUEUE, true);
    }

    @Bean
    public Binding createdBinding() {
        return BindingBuilder
                .bind(notificationQueue())
                .to(sessionExchange())
                .with(SESSION_CREATED);
    }

    @Bean
    public Binding acceptedBinding() {
        return BindingBuilder
                .bind(notificationQueue())
                .to(sessionExchange())
                .with(SESSION_ACCEPTED);
    }

    @Bean
    public Binding rejectedBinding() {
        return BindingBuilder
                .bind(notificationQueue())
                .to(sessionExchange())
                .with(SESSION_REJECTED);
    }

    @Bean
    public Binding completedBinding() {
        return BindingBuilder
                .bind(notificationQueue())
                .to(sessionExchange())
                .with(SESSION_COMPLETED);
    }

    @Bean
    public Binding cancelledBinding() {
        return BindingBuilder
                .bind(notificationQueue())
                .to(sessionExchange())
                .with(SESSION_CANCELLED);
    }

    @Bean
    public DirectExchange deadLetterExchange() {
        return new DirectExchange(DLX, true, false);
    }

    @Bean
    public Queue notificationDLQ() {
        return new Queue(DLQ, true);
    }

    @Bean
    public Binding dlqBinding() {
        return BindingBuilder
                .bind(notificationDLQ())
                .to(deadLetterExchange())
                .with(DLQ_ROUTING_KEY);
    }

    @Bean
    public MessageConverter jsonMessageConverter() {

        Jackson2JsonMessageConverter converter =
                new Jackson2JsonMessageConverter();

        DefaultJackson2JavaTypeMapper typeMapper =
                new DefaultJackson2JavaTypeMapper();

        typeMapper.setTrustedPackages(
                "com.skillsync.session.messaging",
                "com.skillsync.notification.messaging"
        );

        typeMapper.setIdClassMapping(
                Map.of(
                        "com.skillsync.session.messaging.SessionEvent",
                        com.skillsync.notification.messaging.SessionEvent.class
                )
        );

        converter.setJavaTypeMapper(typeMapper);

        return converter;
    }
}