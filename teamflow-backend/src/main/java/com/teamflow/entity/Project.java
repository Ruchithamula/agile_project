package com.teamflow.entity;

import com.teamflow.enums.ProjectStatus;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "projects", indexes = {
    @Index(name = "idx_projects_owner", columnList = "owner_id"),
    @Index(name = "idx_projects_status", columnList = "status")
})
public class Project {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String name;

    @Column(length = 2000)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ProjectStatus status = ProjectStatus.PLANNING;

    @Column(name = "start_date")
    private LocalDate startDate;

    @Column(name = "deadline")
    private LocalDate deadline;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id", nullable = false)
    private User owner;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @OneToMany(mappedBy = "project", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private Set<ProjectMember> members = new HashSet<>();

    @OneToMany(mappedBy = "project", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private Set<UserStory> userStories = new HashSet<>();

    public Project() {}

    public static Builder builder() { return new Builder(); }
    public static class Builder {
        private final Project p = new Project();
        public Builder id(Long v)             { p.id = v; return this; }
        public Builder name(String v)         { p.name = v; return this; }
        public Builder description(String v)  { p.description = v; return this; }
        public Builder status(ProjectStatus v){ p.status = v; return this; }
        public Builder startDate(LocalDate v) { p.startDate = v; return this; }
        public Builder deadline(LocalDate v)  { p.deadline = v; return this; }
        public Builder owner(User v)          { p.owner = v; return this; }
        public Project build()                { return p; }
    }

    public Long getId()                            { return id; }
    public void setId(Long id)                     { this.id = id; }
    public String getName()                        { return name; }
    public void setName(String name)               { this.name = name; }
    public String getDescription()                 { return description; }
    public void setDescription(String description) { this.description = description; }
    public ProjectStatus getStatus()               { return status; }
    public void setStatus(ProjectStatus status)    { this.status = status; }
    public LocalDate getStartDate()                { return startDate; }
    public void setStartDate(LocalDate startDate)  { this.startDate = startDate; }
    public LocalDate getDeadline()                 { return deadline; }
    public void setDeadline(LocalDate deadline)    { this.deadline = deadline; }
    public User getOwner()                         { return owner; }
    public void setOwner(User owner)               { this.owner = owner; }
    public LocalDateTime getCreatedAt()            { return createdAt; }
    public void setCreatedAt(LocalDateTime v)      { this.createdAt = v; }
    public LocalDateTime getUpdatedAt()            { return updatedAt; }
    public void setUpdatedAt(LocalDateTime v)      { this.updatedAt = v; }
    public Set<ProjectMember> getMembers()         { return members; }
    public void setMembers(Set<ProjectMember> members) { this.members = members; }
    public Set<UserStory> getUserStories()         { return userStories; }
}
