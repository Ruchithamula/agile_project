package com.teamflow.entity;

import com.teamflow.enums.Role;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "users", indexes = {
    @Index(name = "idx_users_email", columnList = "email", unique = true),
    @Index(name = "idx_users_username", columnList = "username", unique = true)
})
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String username;

    @Column(nullable = false, unique = true, length = 100)
    private String email;

    @Column(nullable = false)
    private String password;

    @Column(name = "full_name", length = 100)
    private String fullName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Role role = Role.MEMBER;

    @Column(length = 500)
    private String bio;

    @Column(name = "avatar_url", length = 500)
    private String avatarUrl;

    @Column(name = "is_active", nullable = false)
    private boolean active = true;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @OneToMany(mappedBy = "owner", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private Set<Project> ownedProjects = new HashSet<>();

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private Set<ProjectMember> projectMemberships = new HashSet<>();

    @OneToMany(mappedBy = "assignedUser", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private Set<Task> assignedTasks = new HashSet<>();

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private Set<Notification> notifications = new HashSet<>();

    public User() {}

    // Builder pattern
    public static Builder builder() { return new Builder(); }
    public static class Builder {
        private final User u = new User();
        public Builder id(Long v)         { u.id = v; return this; }
        public Builder username(String v) { u.username = v; return this; }
        public Builder email(String v)    { u.email = v; return this; }
        public Builder password(String v) { u.password = v; return this; }
        public Builder fullName(String v) { u.fullName = v; return this; }
        public Builder role(Role v)       { u.role = v; return this; }
        public Builder bio(String v)      { u.bio = v; return this; }
        public Builder avatarUrl(String v){ u.avatarUrl = v; return this; }
        public Builder active(boolean v)  { u.active = v; return this; }
        public User build()               { return u; }
    }

    public Long getId()                             { return id; }
    public void setId(Long id)                      { this.id = id; }
    public String getUsername()                     { return username; }
    public void setUsername(String username)        { this.username = username; }
    public String getEmail()                        { return email; }
    public void setEmail(String email)              { this.email = email; }
    public String getPassword()                     { return password; }
    public void setPassword(String password)        { this.password = password; }
    public String getFullName()                     { return fullName; }
    public void setFullName(String fullName)        { this.fullName = fullName; }
    public Role getRole()                           { return role; }
    public void setRole(Role role)                  { this.role = role; }
    public String getBio()                          { return bio; }
    public void setBio(String bio)                  { this.bio = bio; }
    public String getAvatarUrl()                    { return avatarUrl; }
    public void setAvatarUrl(String avatarUrl)      { this.avatarUrl = avatarUrl; }
    public boolean isActive()                       { return active; }
    public void setActive(boolean active)           { this.active = active; }
    public LocalDateTime getCreatedAt()             { return createdAt; }
    public void setCreatedAt(LocalDateTime v)       { this.createdAt = v; }
    public LocalDateTime getUpdatedAt()             { return updatedAt; }
    public void setUpdatedAt(LocalDateTime v)       { this.updatedAt = v; }
    public Set<Project> getOwnedProjects()          { return ownedProjects; }
    public Set<ProjectMember> getProjectMemberships(){ return projectMemberships; }
    public Set<Task> getAssignedTasks()             { return assignedTasks; }
    public Set<Notification> getNotifications()     { return notifications; }
}
