package com.agrilink.usermanagementservice.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String EXCHANGE_NAME = "agrilink.exchange";
    public static final String NOTIFICATIONS_EXCHANGE = "agrilink.notifications";
    public static final String REVIEW_QUEUE = "ms7.farmer.review.notifications";
    public static final String REVIEW_ROUTING_KEY = "ms7.review.created";

    @Value("${agrilink.rabbitmq.exchange:" + EXCHANGE_NAME + "}")
    private String exchangeName;

    @Bean
    public TopicExchange agrilinkExchange() {
        return new TopicExchange(exchangeName, true, false);
    }

    @Bean
    public TopicExchange notificationsExchange() {
        return new TopicExchange(NOTIFICATIONS_EXCHANGE, true, false);
    }

    @Bean
    public Queue reviewNotificationQueue() {
        return new Queue(REVIEW_QUEUE, true);
    }

    @Bean
    public Binding reviewNotificationBinding() {
        return BindingBuilder
            .bind(reviewNotificationQueue())
            .to(notificationsExchange())
            .with(REVIEW_ROUTING_KEY);
    }

    @Bean
    public MessageConverter jacksonJsonMessageConverter() {
        return new JacksonJsonMessageConverter();
    }
}
