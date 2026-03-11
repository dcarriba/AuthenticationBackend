package com.project.softwarearchi.service.event;

import com.project.softwarearchi.event.EmailVerifiedEvent;
import com.project.softwarearchi.event.UserRegisteredEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class EventPublisherService {

    private static final Logger logger = LoggerFactory.getLogger(EventPublisherService.class);

    private final RabbitTemplate rabbitTemplate;

    @Value("${app.mq.exchange}")
    private String exchange;

    @Value("${app.mq.rk.user-registered}")
    private String rkUserRegistered;

    @Value("${app.mq.rk.email-verified}")
    private String rkEmailVerified;

    public EventPublisherService(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void publishUserRegistered(UUID userId, String email, String tokenId, String tokenClear) {
        UserRegisteredEvent event = new UserRegisteredEvent(userId, email, tokenId, tokenClear);

        rabbitTemplate.convertAndSend(exchange, rkUserRegistered, event, message -> {
            message.getMessageProperties().setHeader("x-correlation-id", UUID.randomUUID().toString());
            message.getMessageProperties().setHeader("x-schema-version", 1);
            return message;
        });

        logger.info("Published UserRegistered event: eventId={}, userId={}, email={}",
                event.getEventId(), userId, email);
    }

    public void publishEmailVerified(UUID userId) {
        EmailVerifiedEvent event = new EmailVerifiedEvent(userId);

        rabbitTemplate.convertAndSend(exchange, rkEmailVerified, event, message -> {
            message.getMessageProperties().setHeader("x-correlation-id", UUID.randomUUID().toString());
            message.getMessageProperties().setHeader("x-schema-version", 1);
            return message;
        });

        logger.info("Published EmailVerified event: eventId={}, userId={}", event.getEventId(), userId);
    }
}