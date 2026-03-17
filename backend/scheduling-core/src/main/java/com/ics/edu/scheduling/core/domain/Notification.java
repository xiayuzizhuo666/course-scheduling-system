package com.ics.edu.scheduling.core.domain;

import java.time.LocalDateTime;

public record Notification(
    Long id,
    Long userId,
    String title,
    String content,
    String type,
    String channel,
    Boolean isRead,
    LocalDateTime createdAt
) {
    public static final String TYPE_SCHEDULE_COMPLETE = "SCHEDULE_COMPLETE";
    public static final String TYPE_SCHEDULE_CHANGE = "SCHEDULE_CHANGE";
    public static final String TYPE_CONFLICT_WARNING = "CONFLICT_WARNING";
    
    public static final String CHANNEL_SYSTEM = "SYSTEM";
    public static final String CHANNEL_EMAIL = "EMAIL";
    public static final String CHANNEL_SMS = "SMS";
}
