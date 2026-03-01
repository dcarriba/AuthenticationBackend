package com.project.softwarearchi.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    @Value("${app.mq.exchange}")
    private String exchange;

    @Value("${app.mq.queue.user-registered}")
    private String queueUserRegistered;

    @Value("${app.mq.queue.user-registered-dlq}")
    private String queueUserRegisteredDlq;

    @Value("${app.mq.rk.user-registered}")
    private String rkUserRegistered;

    // Exchange principal
    @Bean
    public TopicExchange authEventsExchange() {
        return new TopicExchange(exchange, true, false);
    }

    // DLX (Dead Letter Exchange)
    @Bean
    public DirectExchange deadLetterExchange() {
        return new DirectExchange(exchange + ".dlx", true, false);
    }

    // Queue principale avec DLQ
    @Bean
    public Queue userRegisteredQueue() {
        return QueueBuilder.durable(queueUserRegistered)
                .withArgument("x-dead-letter-exchange", exchange + ".dlx")
                .withArgument("x-dead-letter-routing-key", queueUserRegisteredDlq)
                .build();
    }

    // Dead Letter Queue
    @Bean
    public Queue userRegisteredDlq() {
        return new Queue(queueUserRegisteredDlq, true);
    }

    // Binding Queue → Exchange
    @Bean
    public Binding bindingUserRegistered(Queue userRegisteredQueue, TopicExchange authEventsExchange) {
        return BindingBuilder.bind(userRegisteredQueue)
                .to(authEventsExchange)
                .with(rkUserRegistered);
    }

    // Binding DLQ → DLX
    @Bean
    public Binding bindingUserRegisteredDlq(Queue userRegisteredDlq, DirectExchange deadLetterExchange) {
        return BindingBuilder.bind(userRegisteredDlq)
                .to(deadLetterExchange)
                .with(queueUserRegisteredDlq);
    }

    // Converter JSON (deprecated mais fonctionnel pour le TP)
    @Bean
    @SuppressWarnings("removal")
    public Jackson2JsonMessageConverter messageConverter() {
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
        return new Jackson2JsonMessageConverter(objectMapper);
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory, Jackson2JsonMessageConverter messageConverter) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(messageConverter);
        return template;
    }
}
