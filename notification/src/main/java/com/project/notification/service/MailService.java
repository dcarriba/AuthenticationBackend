package com.project.notification.service;

import com.project.notification.NotificationApplication;
import com.project.notification.event.UserRegisteredEvent;
import com.project.notification.listener.NotificationListener;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class MailService {

    private final JavaMailSender mailSender;
    private static final Logger logger = LoggerFactory.getLogger(MailService.class);

    @Value("${app.auth.public-url}")
    private String authPublicUrl;

    public MailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    /**
     * Envoie un email de vérification à l'utilisateur qui vient de s'inscrire.
     * Le lien pointe vers GET /auth/verify?tokenId=...&t=... du service auth.
     */
    public void sendVerificationEmail(UserRegisteredEvent event) {
        String verificationLink = authPublicUrl
                + "/auth/verify?tokenId=" + event.getTokenId()
                + "&t=" + event.getTokenClear();

        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(event.getEmail());
        message.setFrom("noreply@softwarearchi.com");
        message.setSubject("Vérifiez votre adresse email");
        message.setText("""
                Bonjour,

                Merci pour votre inscription.

                Cliquez sur le lien ci-dessous pour vérifier votre adresse email :
                %s

                Ce lien expire dans 30 minutes.

                Si vous n'êtes pas à l'origine de cette inscription, ignorez cet email.
                """.formatted(verificationLink));

        mailSender.send(message);

        logger.info("Verification email sent to {} (eventId={})", event.getEmail(), event.getEventId());
    }
}
