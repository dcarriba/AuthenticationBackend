package com.project.notification.listener;

import com.project.notification.event.UserRegisteredEvent;
import com.project.notification.service.MailService;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

@Service
public class NotificationListener {

    private final MailService mailService;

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
    @RabbitListener(queues = "${app.mq.queue.user-registered}")
    public void onUserRegistered(UserRegisteredEvent event) {
        System.out.printf("[NotificationListener] Événement reçu : userId=%s, email=%s%n",
                event.getUserId(), event.getEmail());

        mailService.sendVerificationEmail(event);
    }
}
