package com.skillsync.notification.config;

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

    public static final String EXCHANGE = "skillsync.session.exchange";

    public static final String QUEUE =
            "skillsync.notification.session.created.queue";

    public static final String ROUTING_KEY =
            "session.created";

    @Bean
    public DirectExchange sessionExchange() {
        return new DirectExchange(EXCHANGE);
    }

    @Bean
    public Queue sessionCreatedNotificationQueue() {
        return new Queue(QUEUE);
    }

    @Bean
    public Binding sessionCreatedBinding() {
        return BindingBuilder
                .bind(sessionCreatedNotificationQueue())
                .to(sessionExchange())
                .with(ROUTING_KEY);
    }

    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }
}