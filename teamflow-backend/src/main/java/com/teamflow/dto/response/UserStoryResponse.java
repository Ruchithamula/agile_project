package com.teamflow.dto.response;

import com.teamflow.entity.UserStory;
import com.teamflow.enums.Priority;
import com.teamflow.enums.StoryStatus;
import java.time.LocalDateTime;

public class UserStoryResponse {
    private Long id; private String title; private String description; private Priority priority;
    private StoryStatus status; private Long projectId; private String projectName;
    private long taskCount; private long completedTaskCount; private LocalDateTime createdAt; private LocalDateTime updatedAt;

    public UserStoryResponse() {}
    public static UserStoryResponse from(UserStory s) {
        UserStoryResponse r = new UserStoryResponse();
        r.id = s.getId(); r.title = s.getTitle(); r.description = s.getDescription();
        r.priority = s.getPriority(); r.status = s.getStatus();
        r.projectId = s.getProject().getId(); r.projectName = s.getProject().getName();
        r.createdAt = s.getCreatedAt(); r.updatedAt = s.getUpdatedAt(); return r;
    }
    public Long getId() { return id; } public String getTitle() { return title; }
    public String getDescription() { return description; } public Priority getPriority() { return priority; }
    public StoryStatus getStatus() { return status; } public Long getProjectId() { return projectId; }
    public String getProjectName() { return projectName; }
    public long getTaskCount() { return taskCount; } public void setTaskCount(long v) { this.taskCount = v; }
    public long getCompletedTaskCount() { return completedTaskCount; } public void setCompletedTaskCount(long v) { this.completedTaskCount = v; }
    public LocalDateTime getCreatedAt() { return createdAt; } public LocalDateTime getUpdatedAt() { return updatedAt; }
}
