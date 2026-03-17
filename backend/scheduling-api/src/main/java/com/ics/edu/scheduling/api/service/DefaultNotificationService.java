package com.ics.edu.scheduling.api.service;

import com.ics.edu.scheduling.core.domain.Notification;
import com.ics.edu.scheduling.core.service.NotificationService;
import com.ics.edu.scheduling.infrastructure.entity.NotificationEntity;
import com.ics.edu.scheduling.infrastructure.repository.NotificationJpaRepository;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class DefaultNotificationService implements NotificationService {

    private final NotificationJpaRepository notificationRepository;
    private final RabbitTemplate rabbitTemplate;
    private final NotificationTemplateService templateService;
    
    private static final String EXCHANGE_NAME = "scheduling.notification";
    private static final String ROUTING_KEY = "notification.send";

    @Autowired
    public DefaultNotificationService(NotificationJpaRepository notificationRepository,
                                      @Nullable RabbitTemplate rabbitTemplate,
                                      NotificationTemplateService templateService) {
        this.notificationRepository = notificationRepository;
        this.rabbitTemplate = rabbitTemplate;
        this.templateService = templateService;
    }

    @Override
    public void sendNotification(Long userId, String title, String content, String type, String channel) {
        NotificationEntity entity = new NotificationEntity();
        entity.setUserId(userId);
        entity.setTitle(title);
        entity.setContent(content);
        entity.setType(type);
        entity.setChannel(channel);
        entity.setIsRead(false);
        entity.setCreatedAt(LocalDateTime.now());
        
        notificationRepository.save(entity);
        
        sendToQueue(userId, title, content, type, channel);
    }

    @Override
    public void sendBatchNotification(List<Long> userIds, String title, String content, String type, String channel) {
        for (Long userId : userIds) {
            sendNotification(userId, title, content, type, channel);
        }
    }

    @Override
    public void sendScheduleCompleteNotification(String semesterId, List<Long> teacherIds, List<Long> classGroupIds) {
        String title = templateService.renderTitle(NotificationTemplateService.TEMPLATE_SCHEDULE_COMPLETE, semesterId);
        String content = templateService.renderContent(NotificationTemplateService.TEMPLATE_SCHEDULE_COMPLETE, semesterId);
        
        sendBatchNotification(teacherIds, title, content, Notification.TYPE_SCHEDULE_COMPLETE, Notification.CHANNEL_SYSTEM);
    }

    @Override
    public void sendScheduleChangeNotification(String semesterId, Long courseId, String changeDescription, List<Long> affectedUserIds) {
        String title = templateService.renderTitle(NotificationTemplateService.TEMPLATE_SCHEDULE_CHANGE, semesterId);
        String content = templateService.renderContent(NotificationTemplateService.TEMPLATE_SCHEDULE_CHANGE, 
            semesterId, courseId.toString(), changeDescription);
        
        sendBatchNotification(affectedUserIds, title, content, Notification.TYPE_SCHEDULE_CHANGE, Notification.CHANNEL_SYSTEM);
    }

    @Override
    public void sendConflictWarningNotification(String semesterId, String conflictDescription, List<Long> adminIds) {
        String title = templateService.renderTitle(NotificationTemplateService.TEMPLATE_CONFLICT_WARNING, semesterId);
        String content = templateService.renderContent(NotificationTemplateService.TEMPLATE_CONFLICT_WARNING, 
            semesterId, conflictDescription);
        
        sendBatchNotification(adminIds, title, content, Notification.TYPE_CONFLICT_WARNING, Notification.CHANNEL_SYSTEM);
    }

    @Override
    public List<Notification> getUserNotifications(Long userId) {
        return notificationRepository.findByUserIdOrderByCreatedAtDesc(userId).stream()
            .map(this::toDomain)
            .collect(Collectors.toList());
    }

    @Override
    public List<Notification> getUnreadNotifications(Long userId) {
        return notificationRepository.findByUserIdAndIsReadFalseOrderByCreatedAtDesc(userId).stream()
            .map(this::toDomain)
            .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void markAsRead(Long notificationId) {
        notificationRepository.markAsRead(notificationId);
    }

    @Override
    @Transactional
    public void markAllAsRead(Long userId) {
        notificationRepository.markAllAsReadByUserId(userId);
    }

    @Override
    public long getUnreadCount(Long userId) {
        return notificationRepository.countByUserIdAndIsReadFalse(userId);
    }
    
    private void sendToQueue(Long userId, String title, String content, String type, String channel) {
        if (rabbitTemplate == null) {
            return;
        }
        try {
            NotificationMessage message = new NotificationMessage(userId, title, content, type, channel);
            rabbitTemplate.convertAndSend(EXCHANGE_NAME, ROUTING_KEY, message);
        } catch (Exception e) {
            // Log error but don't fail the operation
        }
    }
    
    private Notification toDomain(NotificationEntity entity) {
        return new Notification(
            entity.getId(),
            entity.getUserId(),
            entity.getTitle(),
            entity.getContent(),
            entity.getType(),
            entity.getChannel(),
            entity.getIsRead(),
            entity.getCreatedAt()
        );
    }
    
    public record NotificationMessage(
        Long userId,
        String title,
        String content,
        String type,
        String channel
    ) {}
}
