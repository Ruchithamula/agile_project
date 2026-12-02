package com.teamflow.repository;

import com.teamflow.entity.Task;
import com.teamflow.enums.Priority;
import com.teamflow.enums.TaskStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {

    List<Task> findByUserStoryIdOrderByCreatedAtDesc(Long storyId);

    @Query("""
        SELECT t FROM Task t
        WHERE t.userStory.id = :storyId
        AND (:status IS NULL OR t.status = :status)
        AND (:priority IS NULL OR t.priority = :priority)
        AND (:assignedUserId IS NULL OR t.assignedUser.id = :assignedUserId)
        ORDER BY t.createdAt DESC
        """)
    Page<Task> findByStoryIdFiltered(
            @Param("storyId") Long storyId,
            @Param("status") TaskStatus status,
            @Param("priority") Priority priority,
            @Param("assignedUserId") Long assignedUserId,
            Pageable pageable);

    // All tasks accessible by user (through project membership)
    @Query("""
        SELECT t FROM Task t
        JOIN t.userStory s
        JOIN s.project p
        LEFT JOIN p.members pm
        WHERE (p.owner.id = :userId OR pm.user.id = :userId)
        AND (:status IS NULL OR t.status = :status)
        AND (:priority IS NULL OR t.priority = :priority)
        ORDER BY t.dueDate ASC NULLS LAST, t.createdAt DESC
        """)
    Page<Task> findAccessibleTasks(
            @Param("userId") Long userId,
            @Param("status") TaskStatus status,
            @Param("priority") Priority priority,
            Pageable pageable);

    // Tasks assigned to a specific user
    @Query("""
        SELECT t FROM Task t
        WHERE t.assignedUser.id = :userId
        AND (:status IS NULL OR t.status = :status)
        ORDER BY t.dueDate ASC NULLS LAST, t.createdAt DESC
        """)
    Page<Task> findAssignedToUser(
            @Param("userId") Long userId,
            @Param("status") TaskStatus status,
            Pageable pageable);

    @Query("SELECT t FROM Task t WHERE t.assignedUser.id = :userId AND t.status != 'COMPLETED' ORDER BY t.dueDate ASC NULLS LAST")
    List<Task> findPendingTasksForUser(@Param("userId") Long userId);

    // For dashboard stats
    @Query("""
        SELECT COUNT(t) FROM Task t
        JOIN t.userStory s
        JOIN s.project p
        LEFT JOIN p.members pm
        WHERE p.owner.id = :userId OR pm.user.id = :userId
        """)
    long countAccessibleTasks(@Param("userId") Long userId);

    @Query("""
        SELECT COUNT(t) FROM Task t
        JOIN t.userStory s
        JOIN s.project p
        LEFT JOIN p.members pm
        WHERE (p.owner.id = :userId OR pm.user.id = :userId)
        AND t.status = :status
        """)
    long countAccessibleTasksByStatus(@Param("userId") Long userId, @Param("status") TaskStatus status);

    @Query("""
        SELECT COUNT(t) FROM Task t
        JOIN t.userStory s
        JOIN s.project p
        LEFT JOIN p.members pm
        WHERE (p.owner.id = :userId OR pm.user.id = :userId)
        AND t.status != 'COMPLETED'
        AND t.dueDate < :today
        """)
    long countOverdueTasks(@Param("userId") Long userId, @Param("today") LocalDate today);

    // For notification scheduler — tasks due within N hours with an assigned user
    @Query("""
        SELECT t FROM Task t
        WHERE t.assignedUser IS NOT NULL
        AND t.status != 'COMPLETED'
        AND t.dueDate IS NOT NULL
        AND t.dueDate BETWEEN :startDate AND :endDate
        """)
    List<Task> findTasksDueBetween(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

    @Query("""
        SELECT t FROM Task t
        WHERE t.assignedUser IS NOT NULL
        AND t.status != 'COMPLETED'
        AND t.dueDate IS NOT NULL
        AND t.dueDate < :today
        """)
    List<Task> findOverdueTasks(@Param("today") LocalDate today);

    long countByUserStoryId(Long storyId);

    long countByUserStoryIdAndStatus(Long storyId, TaskStatus status);

    @Query("SELECT COUNT(t) FROM Task t WHERE t.userStory.id IN :storyIds")
    long countByStoryIds(@Param("storyIds") List<Long> storyIds);

    @Query("SELECT COUNT(t) FROM Task t WHERE t.userStory.id IN :storyIds AND t.status = :status")
    long countByStoryIdsAndStatus(@Param("storyIds") List<Long> storyIds, @Param("status") TaskStatus status);
}
