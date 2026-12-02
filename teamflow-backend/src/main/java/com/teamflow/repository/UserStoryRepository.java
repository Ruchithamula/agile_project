package com.teamflow.repository;

import com.teamflow.entity.UserStory;
import com.teamflow.enums.Priority;
import com.teamflow.enums.StoryStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UserStoryRepository extends JpaRepository<UserStory, Long> {

    List<UserStory> findByProjectIdOrderByCreatedAtDesc(Long projectId);

    Page<UserStory> findByProjectId(Long projectId, Pageable pageable);

    @Query("""
        SELECT s FROM UserStory s
        WHERE s.project.id = :projectId
        AND (:status IS NULL OR s.status = :status)
        AND (:priority IS NULL OR s.priority = :priority)
        ORDER BY s.createdAt DESC
        """)
    Page<UserStory> findByProjectIdFiltered(
            @Param("projectId") Long projectId,
            @Param("status") StoryStatus status,
            @Param("priority") Priority priority,
            Pageable pageable);

    long countByProjectId(Long projectId);

    long countByProjectIdAndStatus(Long projectId, StoryStatus status);

    @Query("SELECT COUNT(s) FROM UserStory s WHERE s.project.id IN :projectIds")
    long countByProjectIds(@Param("projectIds") List<Long> projectIds);
}
