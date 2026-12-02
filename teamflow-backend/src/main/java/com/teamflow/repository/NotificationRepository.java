package com.teamflow.repository;

import com.teamflow.entity.Notification;
import com.teamflow.enums.NotificationStatus;
import com.teamflow.enums.NotificationType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {

    Page<Notification> findByUserIdOrderByCreatedAtDesc(Long userId, Pageable pageable);

    List<Notification> findByUserIdAndReadFalseOrderByCreatedAtDesc(Long userId);

    long countByUserIdAndReadFalse(Long userId);

    // Prevent duplicate: same task + same type for a user
    boolean existsByUserIdAndTaskIdAndType(Long userId, Long taskId, NotificationType type);

    // Notifications needing retry (FAILED with retryCount < maxRetry)
    @Query("""
        SELECT n FROM Notification n
        WHERE n.status = 'FAILED'
        AND n.retryCount < :maxRetry
        ORDER BY n.updatedAt ASC
        """)
    List<Notification> findFailedNotificationsForRetry(@Param("maxRetry") int maxRetry);

    // PENDING notifications not yet processed
    @Query("SELECT n FROM Notification n WHERE n.status = 'PENDING' ORDER BY n.createdAt ASC")
    List<Notification> findPendingNotifications();

    @Query("""
        SELECT COUNT(n) FROM Notification n
        WHERE n.user.id = :userId AND n.read = false
        """)
    long countUnreadByUserId(@Param("userId") Long userId);
}
