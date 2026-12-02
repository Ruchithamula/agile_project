package com.teamflow.dto.response;

import com.teamflow.entity.Notification;
import com.teamflow.enums.NotificationStatus;
import com.teamflow.enums.NotificationType;
import java.time.LocalDateTime;

public class NotificationResponse {
    private Long id; private String message; private NotificationType type; private boolean read;
    private NotificationStatus status; private Long taskId; private String taskTitle; private Long userId; private LocalDateTime createdAt;

    public NotificationResponse() {}
    public static NotificationResponse from(Notification n) {
        NotificationResponse r = new NotificationResponse();
        r.id = n.getId(); r.message = n.getMessage(); r.type = n.getType(); r.read = n.isRead();
        r.status = n.getStatus(); r.taskId = n.getTask() != null ? n.getTask().getId() : null;
        r.taskTitle = n.getTask() != null ? n.getTask().getTitle() : null;
        r.userId = n.getUser().getId(); r.createdAt = n.getCreatedAt(); return r;
    }
    public Long getId() { return id; } public String getMessage() { return message; }
    public NotificationType getType() { return type; } public boolean isRead() { return read; }
    public NotificationStatus getStatus() { return status; } public Long getTaskId() { return taskId; }
    public String getTaskTitle() { return taskTitle; } public Long getUserId() { return userId; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
