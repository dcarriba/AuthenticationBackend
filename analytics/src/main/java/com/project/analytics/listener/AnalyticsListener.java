package com.project.analytics.listener;

import com.project.analytics.event.EmailVerifiedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

import java.util.concurrent.atomic.AtomicInteger;

@Service
public class AnalyticsListener {

    private static final Logger logger = LoggerFactory.getLogger(AnalyticsListener.class);
    private final AtomicInteger emailVerifiedCount = new AtomicInteger(0);

    @RabbitListener(queues = "${app.mq.queue.email-verified}")
    public void onEmailVerified(EmailVerifiedEvent event) {
        int count = emailVerifiedCount.incrementAndGet();
        logger.info("EmailVerified event received: userId={}, eventId={}, totalVerified={}",
                event.getUserId(), event.getEventId(), count);
    }
}
