package com.teamflow.dto.request;

import com.teamflow.enums.Priority;
import com.teamflow.enums.StoryStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class UserStoryRequest {
    @NotBlank(message = "Story title is required")
    @Size(min = 2, max = 200)
    private String title;
    @Size(max = 2000)
    private String description;
    private Priority priority;
    private StoryStatus status;

    public String getTitle() { return title; } public void setTitle(String v) { this.title = v; }
    public String getDescription() { return description; } public void setDescription(String v) { this.description = v; }
    public Priority getPriority() { return priority; } public void setPriority(Priority v) { this.priority = v; }
    public StoryStatus getStatus() { return status; } public void setStatus(StoryStatus v) { this.status = v; }
}
