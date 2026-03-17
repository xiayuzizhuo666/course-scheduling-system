package com.ics.edu.scheduling.core.service;

import com.ics.edu.scheduling.core.domain.Notification;
import java.util.List;

public interface NotificationService {
    
    void sendNotification(Long userId, String title, String content, String type, String channel);
    
    void sendBatchNotification(List<Long> userIds, String title, String content, String type, String channel);
    
    void sendScheduleCompleteNotification(String semesterId, List<Long> teacherIds, List<Long> classGroupIds);
    
    void sendScheduleChangeNotification(String semesterId, Long courseId, String changeDescription, List<Long> affectedUserIds);
    
    void sendConflictWarningNotification(String semesterId, String conflictDescription, List<Long> adminIds);
    
    List<Notification> getUserNotifications(Long userId);
    
    List<Notification> getUnreadNotifications(Long userId);
    
    void markAsRead(Long notificationId);
    
    void markAllAsRead(Long userId);
    
    long getUnreadCount(Long userId);
}
