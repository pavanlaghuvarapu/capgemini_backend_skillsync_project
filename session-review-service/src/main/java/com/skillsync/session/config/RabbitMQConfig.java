package com.skillsync.session.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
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
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }
}