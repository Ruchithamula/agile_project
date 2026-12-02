package com.teamflow.service;

import com.teamflow.dto.response.NotificationResponse;
import com.teamflow.dto.response.PagedResponse;
import com.teamflow.entity.Notification;
import com.teamflow.entity.Task;
import com.teamflow.entity.User;
import com.teamflow.enums.NotificationStatus;
import com.teamflow.enums.NotificationType;
import com.teamflow.exception.AccessDeniedException;
import com.teamflow.exception.ResourceNotFoundException;
import com.teamflow.repository.NotificationRepository;
import com.teamflow.security.UserPrincipal;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;

@Service
public class NotificationService {
    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);
    private final NotificationRepository notificationRepository;
    @Value("${app.notification.max-retry-attempts}") private int maxRetryAttempts;

    public NotificationService(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    @Transactional(readOnly = true)
    public PagedResponse<NotificationResponse> getNotifications(UserPrincipal principal, Pageable pageable) {
        Page<Notification> page = notificationRepository.findByUserIdOrderByCreatedAtDesc(principal.getId(), pageable);
        return PagedResponse.from(page.map(NotificationResponse::from));
    }

    @Transactional(readOnly = true)
    public long getUnreadCount(UserPrincipal principal) {
        return notificationRepository.countUnreadByUserId(principal.getId());
    }

    @Transactional
    public NotificationResponse markAsRead(Long id, UserPrincipal principal) {
        Notification n = notificationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Notification", "id", id));
        if (!n.getUser().getId().equals(principal.getId())) throw new AccessDeniedException("You can only mark your own notifications as read");
        n.setRead(true);
        return NotificationResponse.from(notificationRepository.save(n));
    }

    @Transactional
    public void markAllAsRead(UserPrincipal principal) {
        notificationRepository.findByUserIdAndReadFalseOrderByCreatedAtDesc(principal.getId()).forEach(n -> n.setRead(true));
    }

    @Async("notificationExecutor")
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void createNotificationAsync(User user, Task task, NotificationType type, String message) {
        try {
            if (notificationRepository.existsByUserIdAndTaskIdAndType(user.getId(), task.getId(), type)) return;
            Notification n = Notification.builder().user(user).task(task).type(type).message(message).status(NotificationStatus.PENDING).retryCount(0).build();
            n = notificationRepository.save(n);
            processNotification(n.getId());
        } catch (Exception e) {
            log.error("Failed to create notification for user={}, task={}: {}", user.getId(), task.getId(), e.getMessage(), e);
        }
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void processNotification(Long id) {
        Notification n = notificationRepository.findById(id).orElse(null);
        if (n == null || n.getStatus() == NotificationStatus.SENT) return;
        try {
            log.info("[NOTIFICATION SENT] user={} | type={} | msg={}", n.getUser().getId(), n.getType(), n.getMessage());
            n.setStatus(NotificationStatus.SENT); n.setProcessedAt(LocalDateTime.now());
            notificationRepository.save(n);
        } catch (Exception e) {
            n.setRetryCount(n.getRetryCount() + 1); n.setLastError(e.getMessage());
            n.setStatus(NotificationStatus.FAILED); notificationRepository.save(n);
            log.error("Notification id={} failed (attempt {}): {}", id, n.getRetryCount(), e.getMessage());
        }
    }

    @Transactional
    public void retryFailedNotifications() {
        notificationRepository.findFailedNotificationsForRetry(maxRetryAttempts).forEach(n -> {
            log.info("Retrying notification id={}, attempt={}", n.getId(), n.getRetryCount() + 1);
            n.setStatus(NotificationStatus.PENDING); notificationRepository.save(n);
            processNotification(n.getId());
        });
    }
}
