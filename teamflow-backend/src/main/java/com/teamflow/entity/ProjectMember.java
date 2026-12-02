package com.teamflow.entity;

import com.teamflow.enums.Role;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "project_members",
    uniqueConstraints = @UniqueConstraint(name = "uk_project_user", columnNames = {"project_id", "user_id"}),
    indexes = {
        @Index(name = "idx_pm_project", columnList = "project_id"),
        @Index(name = "idx_pm_user", columnList = "user_id")
    }
)
public class ProjectMember {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "project_id", nullable = false)
    private Project project;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(name = "project_role", nullable = false, length = 20)
    private Role projectRole = Role.MEMBER;

    @CreationTimestamp
    @Column(name = "joined_at", nullable = false, updatable = false)
    private LocalDateTime joinedAt;

    public ProjectMember() {}

    public static Builder builder() { return new Builder(); }
    public static class Builder {
        private final ProjectMember pm = new ProjectMember();
        public Builder id(Long v)             { pm.id = v; return this; }
        public Builder project(Project v)     { pm.project = v; return this; }
        public Builder user(User v)           { pm.user = v; return this; }
        public Builder projectRole(Role v)    { pm.projectRole = v; return this; }
        public ProjectMember build()          { return pm; }
    }

    public Long getId()                          { return id; }
    public void setId(Long id)                   { this.id = id; }
    public Project getProject()                  { return project; }
    public void setProject(Project project)      { this.project = project; }
    public User getUser()                        { return user; }
    public void setUser(User user)               { this.user = user; }
    public Role getProjectRole()                 { return projectRole; }
    public void setProjectRole(Role projectRole) { this.projectRole = projectRole; }
    public LocalDateTime getJoinedAt()           { return joinedAt; }
    public void setJoinedAt(LocalDateTime v)     { this.joinedAt = v; }
}
