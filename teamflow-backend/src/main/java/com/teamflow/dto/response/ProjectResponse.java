package com.teamflow.dto.response;

import com.teamflow.entity.Project;
import com.teamflow.entity.User;
import com.teamflow.enums.ProjectStatus;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class ProjectResponse {
    private Long id; private String name; private String description; private ProjectStatus status;
    private LocalDate startDate; private LocalDate deadline; private UserSummary owner;
    private List<ProjectMemberResponse> members; private long storyCount; private long taskCount;
    private long completedTaskCount; private LocalDateTime createdAt; private LocalDateTime updatedAt;

    public ProjectResponse() {}
    public static ProjectResponse from(Project p) {
        ProjectResponse r = new ProjectResponse();
        r.id = p.getId(); r.name = p.getName(); r.description = p.getDescription();
        r.status = p.getStatus(); r.startDate = p.getStartDate(); r.deadline = p.getDeadline();
        r.owner = UserSummary.from(p.getOwner()); r.createdAt = p.getCreatedAt(); r.updatedAt = p.getUpdatedAt();
        return r;
    }

    public static class UserSummary {
        private Long id; private String username; private String fullName; private String email; private String avatarUrl;
        public UserSummary() {}
        public static UserSummary from(User u) {
            if (u == null) return null;
            UserSummary s = new UserSummary(); s.id = u.getId(); s.username = u.getUsername();
            s.fullName = u.getFullName(); s.email = u.getEmail(); s.avatarUrl = u.getAvatarUrl(); return s;
        }
        public Long getId() { return id; } public String getUsername() { return username; }
        public String getFullName() { return fullName; } public String getEmail() { return email; }
        public String getAvatarUrl() { return avatarUrl; }
    }

    public Long getId() { return id; } public String getName() { return name; }
    public String getDescription() { return description; } public ProjectStatus getStatus() { return status; }
    public LocalDate getStartDate() { return startDate; } public LocalDate getDeadline() { return deadline; }
    public UserSummary getOwner() { return owner; }
    public List<ProjectMemberResponse> getMembers() { return members; }
    public void setMembers(List<ProjectMemberResponse> m) { this.members = m; }
    public long getStoryCount() { return storyCount; } public void setStoryCount(long v) { this.storyCount = v; }
    public long getTaskCount() { return taskCount; } public void setTaskCount(long v) { this.taskCount = v; }
    public long getCompletedTaskCount() { return completedTaskCount; } public void setCompletedTaskCount(long v) { this.completedTaskCount = v; }
    public LocalDateTime getCreatedAt() { return createdAt; } public LocalDateTime getUpdatedAt() { return updatedAt; }
}
