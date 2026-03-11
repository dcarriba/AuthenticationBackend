package com.project.notification.listener;

import com.project.notification.event.UserRegisteredEvent;
import com.project.notification.service.MailService;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class NotificationListener {

    private final MailService mailService;
    private static final Logger logger = LoggerFactory.getLogger(NotificationListener.class);

    public NotificationListener(MailService mailService) {
        this.mailService = mailService;
    }

    /**
     * Consomme les messages de la queue "notification.user-registered".
     * Spring désérialise automatiquement le JSON en UserRegisteredEvent
     * grâce au Jackson2JsonMessageConverter configuré dans RabbitMQConfig.
     *
     * Si une exception est levée, le message est rejeté et envoyé en DLQ
     * (configurée côté auth service).
     */
    @RabbitListener(queues = "${app.mq.queue.user-registered}", containerFactory = "rabbitListenerContainerFactory")
    public void onUserRegistered(UserRegisteredEvent event) {

        logger.info("Event received: userId={}, email={}", event.getUserId(), event.getEmail());
        mailService.sendVerificationEmail(event);
    }
}
