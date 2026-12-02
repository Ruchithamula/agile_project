package com.teamflow.entity;

import com.teamflow.enums.Priority;
import com.teamflow.enums.StoryStatus;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "user_stories", indexes = {
    @Index(name = "idx_stories_project", columnList = "project_id"),
    @Index(name = "idx_stories_status", columnList = "status"),
    @Index(name = "idx_stories_priority", columnList = "priority")
})
public class UserStory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(length = 2000)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Priority priority = Priority.MEDIUM;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StoryStatus status = StoryStatus.BACKLOG;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "project_id", nullable = false)
    private Project project;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @OneToMany(mappedBy = "userStory", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private Set<Task> tasks = new HashSet<>();

    public UserStory() {}

    public static Builder builder() { return new Builder(); }
    public static class Builder {
        private final UserStory s = new UserStory();
        public Builder id(Long v)             { s.id = v; return this; }
        public Builder title(String v)        { s.title = v; return this; }
        public Builder description(String v)  { s.description = v; return this; }
        public Builder priority(Priority v)   { s.priority = v; return this; }
        public Builder status(StoryStatus v)  { s.status = v; return this; }
        public Builder project(Project v)     { s.project = v; return this; }
        public UserStory build()              { return s; }
    }

    public Long getId()                            { return id; }
    public void setId(Long id)                     { this.id = id; }
    public String getTitle()                       { return title; }
    public void setTitle(String title)             { this.title = title; }
    public String getDescription()                 { return description; }
    public void setDescription(String description) { this.description = description; }
    public Priority getPriority()                  { return priority; }
    public void setPriority(Priority priority)     { this.priority = priority; }
    public StoryStatus getStatus()                 { return status; }
    public void setStatus(StoryStatus status)      { this.status = status; }
    public Project getProject()                    { return project; }
    public void setProject(Project project)        { this.project = project; }
    public LocalDateTime getCreatedAt()            { return createdAt; }
    public void setCreatedAt(LocalDateTime v)      { this.createdAt = v; }
    public LocalDateTime getUpdatedAt()            { return updatedAt; }
    public void setUpdatedAt(LocalDateTime v)      { this.updatedAt = v; }
    public Set<Task> getTasks()                    { return tasks; }
}
