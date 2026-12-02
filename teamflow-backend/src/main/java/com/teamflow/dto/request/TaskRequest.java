package com.teamflow.dto.request;

import com.teamflow.enums.Priority;
import com.teamflow.enums.TaskStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public class TaskRequest {
    @NotBlank(message = "Task title is required") @Size(min = 2, max = 200)
    private String title;
    @Size(max = 2000) private String description;
    private Priority priority; private TaskStatus status; private LocalDate dueDate; private Long assignedUserId;

    public String getTitle() { return title; } public void setTitle(String v) { this.title = v; }
    public String getDescription() { return description; } public void setDescription(String v) { this.description = v; }
    public Priority getPriority() { return priority; } public void setPriority(Priority v) { this.priority = v; }
    public TaskStatus getStatus() { return status; } public void setStatus(TaskStatus v) { this.status = v; }
    public LocalDate getDueDate() { return dueDate; } public void setDueDate(LocalDate v) { this.dueDate = v; }
    public Long getAssignedUserId() { return assignedUserId; } public void setAssignedUserId(Long v) { this.assignedUserId = v; }
}
