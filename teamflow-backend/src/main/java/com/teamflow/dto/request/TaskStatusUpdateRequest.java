package com.teamflow.dto.request;

import com.teamflow.enums.TaskStatus;
import jakarta.validation.constraints.NotNull;

public class TaskStatusUpdateRequest {
    @NotNull(message = "Status is required")
    private TaskStatus status;

    public TaskStatus getStatus() { return status; } public void setStatus(TaskStatus v) { this.status = v; }
}
