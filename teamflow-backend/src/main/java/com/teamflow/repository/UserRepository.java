package com.teamflow.repository;

import com.teamflow.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByUsername(String username);

    Optional<User> findByEmail(String email);

    Optional<User> findByUsernameOrEmail(String username, String email);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    @Query("SELECT u FROM User u WHERE u.active = true ORDER BY u.createdAt DESC")
    List<User> findAllActiveUsers();

    @Query("""
        SELECT u FROM User u
        WHERE u.id NOT IN (
            SELECT pm.user.id FROM ProjectMember pm WHERE pm.project.id = :projectId
        ) AND u.active = true
        """)
    List<User> findUsersNotInProject(@Param("projectId") Long projectId);
}
