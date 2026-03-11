package com.project.notification.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    @Value("${app.mq.queue.user-registered}")
    private String queueUserRegistered;

    @Value("${app.mq.queue.user-registered-dlq}")
    private String queueUserRegisteredDlq;

    /**
     * Déclare la queue côté notification également.
     * RabbitMQ est idempotent : si auth l'a déjà créée avec les mêmes paramètres,
     * aucun conflit. Cela évite le crash au démarrage si notification démarre avant auth.
     */
    @Bean
    public Queue userRegisteredQueue() {
        return QueueBuilder.durable(queueUserRegistered)
                .withArgument("x-dead-letter-exchange", "auth.events.dlx")
                .withArgument("x-dead-letter-routing-key", queueUserRegisteredDlq)
                .build();
    }

    /**
     * Converter JSON pour désérialiser automatiquement les messages RabbitMQ en objets Java.
     * Doit être le même ObjectMapper que celui utilisé dans le service auth pour la sérialisation.
     */
    @Bean
    @SuppressWarnings("removal")
    public Jackson2JsonMessageConverter messageConverter() {
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
        return new Jackson2JsonMessageConverter(objectMapper);
    }

    /**
     * Factory pour les listeners RabbitMQ.
     * On lui injecte le converter JSON pour que @RabbitListener désérialise
     * automatiquement le payload JSON en objet Java.
     */
    @Bean
    public SimpleRabbitListenerContainerFactory rabbitListenerContainerFactory(
            ConnectionFactory connectionFactory,
            Jackson2JsonMessageConverter messageConverter) {
        SimpleRabbitListenerContainerFactory factory = new SimpleRabbitListenerContainerFactory();
        factory.setConnectionFactory(connectionFactory);
        factory.setMessageConverter(messageConverter);
        factory.setDefaultRequeueRejected(false);
        return factory;
    }
}
