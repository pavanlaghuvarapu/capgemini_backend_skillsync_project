package com.skillsync.notification.config;

import org.springframework.amqp.rabbit.config.RetryInterceptorBuilder;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.rabbit.retry.RepublishMessageRecoverer;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.retry.interceptor.RetryOperationsInterceptor;

@Configuration
public class RabbitMQDLQConfig {

    @Bean
    public RetryOperationsInterceptor retryInterceptor(
            RabbitTemplate rabbitTemplate) {

        return RetryInterceptorBuilder
                .stateless()
                .maxAttempts(3)
                .recoverer(
                        new RepublishMessageRecoverer(
                                rabbitTemplate,
                                RabbitMQConfig.DLX,
                                RabbitMQConfig.DLQ_ROUTING_KEY
                        )
                )
                .build();
    }

    @Bean
    public SimpleRabbitListenerContainerFactory dlqListenerFactory(
            ConnectionFactory connectionFactory,
            RetryOperationsInterceptor retryInterceptor,
            MessageConverter jsonMessageConverter) {

        SimpleRabbitListenerContainerFactory factory =
                new SimpleRabbitListenerContainerFactory();

        factory.setConnectionFactory(connectionFactory);

        factory.setMessageConverter(jsonMessageConverter);

        factory.setAdviceChain(retryInterceptor);

        return factory;
    }
}