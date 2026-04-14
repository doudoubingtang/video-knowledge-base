package com.vkb.video.config;

import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String EXCHANGE_NAME = "video.exchange";
    public static final String QUEUE_NAME = "video.analyze.queue";
    public static final String ROUTING_KEY = "video.analyze";

    @Bean
    public DirectExchange videoExchange() {
        return new DirectExchange(EXCHANGE_NAME, true, false);
    }

    @Bean
    public Queue videoAnalyzeQueue() {
        return QueueBuilder.durable(QUEUE_NAME)
                .withArgument("x-dead-letter-exchange", "video.dlx.exchange")
                .withArgument("x-dead-letter-routing-key", "video.analyze.dlq")
                .build();
    }

    @Bean
    public Binding videoBinding(Queue videoAnalyzeQueue, DirectExchange videoExchange) {
        return BindingBuilder.bind(videoAnalyzeQueue)
                .to(videoExchange)
                .with(ROUTING_KEY);
    }
}
