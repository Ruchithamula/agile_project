package com.teamflow.async;

import com.teamflow.entity.Task;
import com.teamflow.enums.NotificationType;
import com.teamflow.repository.TaskRepository;
import com.teamflow.service.NotificationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.List;

@Component
public class NotificationScheduler {
    private static final Logger log = LoggerFactory.getLogger(NotificationScheduler.class);
    private final TaskRepository taskRepository;
    private final NotificationService notificationService;
    @Value("${app.notification.due-soon-hours}") private int dueSoonHours;

    public NotificationScheduler(TaskRepository taskRepository, NotificationService notificationService) {
        this.taskRepository = taskRepository; this.notificationService = notificationService;
    }

    @Scheduled(cron = "${app.notification.check-cron}")
    @Transactional(readOnly = true)
    public void checkDeadlines() {
        log.info("NotificationScheduler: starting deadline check");
        LocalDate today = LocalDate.now();
        LocalDate end = today.plusDays((dueSoonHours + 23) / 24);

        List<Task> dueSoon = taskRepository.findTasksDueBetween(today, end);
        log.info("NotificationScheduler: {} tasks due soon", dueSoon.size());
        for (Task t : dueSoon) {
            if (t.getAssignedUser() == null) continue;
            notificationService.createNotificationAsync(t.getAssignedUser(), t, NotificationType.TASK_DUE_SOON,
                    "Task \"" + t.getTitle() + "\" is due on " + t.getDueDate() + ". Please complete it on time.");
        }

        List<Task> overdue = taskRepository.findOverdueTasks(today);
        log.info("NotificationScheduler: {} overdue tasks", overdue.size());
        for (Task t : overdue) {
            if (t.getAssignedUser() == null) continue;
            notificationService.createNotificationAsync(t.getAssignedUser(), t, NotificationType.TASK_OVERDUE,
                    "Task \"" + t.getTitle() + "\" was due on " + t.getDueDate() + " and is overdue.");
        }
        log.info("NotificationScheduler: deadline check complete");
    }

    @Scheduled(fixedDelayString = "1800000", initialDelayString = "60000")
    public void retryFailed() {
        log.info("NotificationScheduler: retrying failed notifications");
        notificationService.retryFailedNotifications();
    }
}
