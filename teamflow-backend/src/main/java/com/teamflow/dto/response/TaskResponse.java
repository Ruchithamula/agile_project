package com.teamflow.dto.response;

import com.teamflow.entity.Task;
import com.teamflow.entity.User;
import com.teamflow.enums.Priority;
import com.teamflow.enums.TaskStatus;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class TaskResponse {
    private Long id; private String title; private String description; private Priority priority;
    private TaskStatus status; private LocalDate dueDate; private boolean overdue;
    private Long storyId; private String storyTitle; private Long projectId; private String projectName;
    private AssignedUser assignedUser; private LocalDateTime createdAt; private LocalDateTime updatedAt;

    public TaskResponse() {}
    public static TaskResponse from(Task t) {
        TaskResponse r = new TaskResponse();
        r.id = t.getId(); r.title = t.getTitle(); r.description = t.getDescription();
        r.priority = t.getPriority(); r.status = t.getStatus(); r.dueDate = t.getDueDate();
        r.overdue = t.getDueDate() != null && t.getStatus() != TaskStatus.COMPLETED && t.getDueDate().isBefore(LocalDate.now());
        r.storyId = t.getUserStory().getId(); r.storyTitle = t.getUserStory().getTitle();
        r.projectId = t.getUserStory().getProject().getId(); r.projectName = t.getUserStory().getProject().getName();
        r.assignedUser = t.getAssignedUser() != null ? AssignedUser.from(t.getAssignedUser()) : null;
        r.createdAt = t.getCreatedAt(); r.updatedAt = t.getUpdatedAt(); return r;
    }

    public static class AssignedUser {
        private Long id; private String username; private String fullName; private String avatarUrl;
        public AssignedUser() {}
        public static AssignedUser from(User u) {
            AssignedUser a = new AssignedUser(); a.id = u.getId(); a.username = u.getUsername();
            a.fullName = u.getFullName(); a.avatarUrl = u.getAvatarUrl(); return a;
        }
        public Long getId() { return id; } public String getUsername() { return username; }
        public String getFullName() { return fullName; } public String getAvatarUrl() { return avatarUrl; }
    }

    public Long getId() { return id; } public String getTitle() { return title; }
    public String getDescription() { return description; } public Priority getPriority() { return priority; }
    public TaskStatus getStatus() { return status; } public LocalDate getDueDate() { return dueDate; }
    public boolean isOverdue() { return overdue; } public Long getStoryId() { return storyId; }
    public String getStoryTitle() { return storyTitle; } public Long getProjectId() { return projectId; }
    public String getProjectName() { return projectName; } public AssignedUser getAssignedUser() { return assignedUser; }
    public LocalDateTime getCreatedAt() { return createdAt; } public LocalDateTime getUpdatedAt() { return updatedAt; }
}
