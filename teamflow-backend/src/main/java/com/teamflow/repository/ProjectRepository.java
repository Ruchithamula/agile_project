package com.teamflow.repository;

import com.teamflow.entity.Project;
import com.teamflow.enums.ProjectStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {

    // Projects owned by user OR where user is a member
    @Query("""
        SELECT DISTINCT p FROM Project p
        LEFT JOIN p.members pm
        WHERE p.owner.id = :userId OR pm.user.id = :userId
        ORDER BY p.createdAt DESC
        """)
    List<Project> findAccessibleByUserId(@Param("userId") Long userId);

    @Query("""
        SELECT DISTINCT p FROM Project p
        LEFT JOIN p.members pm
        WHERE (p.owner.id = :userId OR pm.user.id = :userId)
        AND (:status IS NULL OR p.status = :status)
        """)
    Page<Project> findAccessibleByUserIdAndStatus(
            @Param("userId") Long userId,
            @Param("status") ProjectStatus status,
            Pageable pageable);

    // Check if user has access (owner or member)
    @Query("""
        SELECT COUNT(p) > 0 FROM Project p
        LEFT JOIN p.members pm
        WHERE p.id = :projectId AND (p.owner.id = :userId OR pm.user.id = :userId)
        """)
    boolean isUserProjectMember(@Param("projectId") Long projectId, @Param("userId") Long userId);

    @Query("SELECT COUNT(p) FROM Project p WHERE p.status = :status")
    long countByStatus(@Param("status") ProjectStatus status);

    @Query("""
        SELECT DISTINCT p FROM Project p
        LEFT JOIN p.members pm
        WHERE p.owner.id = :userId OR pm.user.id = :userId
        """)
    List<Project> findAllAccessibleByUserId(@Param("userId") Long userId);

    Optional<Project> findByIdAndOwnerId(Long id, Long ownerId);
}
