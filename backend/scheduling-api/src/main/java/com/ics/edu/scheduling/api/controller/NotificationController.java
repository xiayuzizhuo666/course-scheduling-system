package com.ics.edu.scheduling.api.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import cn.dev33.satoken.stp.StpUtil;
import com.ics.edu.scheduling.common.model.ApiResponse;
import com.ics.edu.scheduling.common.model.TraceContext;
import com.ics.edu.scheduling.core.domain.Notification;
import com.ics.edu.scheduling.core.service.NotificationService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/notifications")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @SaCheckPermission("notification:read")
    @GetMapping
    public ApiResponse<List<NotificationResponse>> list() {
        Long userId = StpUtil.getLoginIdAsLong();
        List<Notification> notifications = notificationService.getUserNotifications(userId);
        
        List<NotificationResponse> response = notifications.stream()
            .map(this::toResponse)
            .collect(Collectors.toList());
        
        return ApiResponse.success(response, TraceContext.getOrCreateTraceId());
    }

    @SaCheckPermission("notification:read")
    @GetMapping("/unread")
    public ApiResponse<List<NotificationResponse>> listUnread() {
        Long userId = StpUtil.getLoginIdAsLong();
        List<Notification> notifications = notificationService.getUnreadNotifications(userId);
        
        List<NotificationResponse> response = notifications.stream()
            .map(this::toResponse)
            .collect(Collectors.toList());
        
        return ApiResponse.success(response, TraceContext.getOrCreateTraceId());
    }

    @SaCheckPermission("notification:read")
    @GetMapping("/unread-count")
    public ApiResponse<UnreadCountResponse> getUnreadCount() {
        Long userId = StpUtil.getLoginIdAsLong();
        long count = notificationService.getUnreadCount(userId);
        
        return ApiResponse.success(new UnreadCountResponse(count), TraceContext.getOrCreateTraceId());
    }

    @SaCheckPermission("notification:manage")
    @PostMapping("/{id}/read")
    public ApiResponse<Void> markAsRead(@PathVariable Long id) {
        notificationService.markAsRead(id);
        return ApiResponse.success(null, TraceContext.getOrCreateTraceId());
    }

    @SaCheckPermission("notification:manage")
    @PostMapping("/read-all")
    public ApiResponse<Void> markAllAsRead() {
        Long userId = StpUtil.getLoginIdAsLong();
        notificationService.markAllAsRead(userId);
        return ApiResponse.success(null, TraceContext.getOrCreateTraceId());
    }

    private NotificationResponse toResponse(Notification notification) {
        return new NotificationResponse(
            notification.id(),
            notification.title(),
            notification.content(),
            notification.type(),
            notification.channel(),
            notification.isRead(),
            notification.createdAt()
        );
    }

    public record NotificationResponse(
        Long id,
        String title,
        String content,
        String type,
        String channel,
        Boolean isRead,
        java.time.LocalDateTime createdAt
    ) {}

    public record UnreadCountResponse(long count) {}
}
