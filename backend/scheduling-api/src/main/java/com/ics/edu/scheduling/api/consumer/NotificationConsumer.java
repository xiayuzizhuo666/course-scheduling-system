package com.ics.edu.scheduling.api.consumer;

import com.ics.edu.scheduling.api.config.RabbitMQConfig;
import com.ics.edu.scheduling.api.service.DefaultNotificationService;
import com.ics.edu.scheduling.api.service.DefaultNotificationService.NotificationMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "spring.rabbitmq.host")
public class NotificationConsumer {

    private static final Logger log = LoggerFactory.getLogger(NotificationConsumer.class);

    private final DefaultNotificationService notificationService;

    public NotificationConsumer(DefaultNotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @RabbitListener(queues = RabbitMQConfig.NOTIFICATION_QUEUE)
    public void handleNotification(NotificationMessage message) {
        log.info("Received notification message: type={}, userId={}, title={}", 
                message.type(), message.userId(), message.title());
        
        try {
            notificationService.sendNotification(
                message.userId(),
                message.title(),
                message.content(),
                message.type(),
                message.channel()
            );
            log.info("Notification processed successfully: userId={}, title={}", 
                    message.userId(), message.title());
        } catch (Exception e) {
            log.error("Failed to process notification: userId={}, title={}, error={}", 
                    message.userId(), message.title(), e.getMessage(), e);
            throw e;
        }
    }
}
