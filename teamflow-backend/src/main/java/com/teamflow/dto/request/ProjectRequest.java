package com.teamflow.dto.request;

import com.teamflow.enums.ProjectStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public class ProjectRequest {
    @NotBlank(message = "Project name is required")
    @Size(min = 2, max = 150)
    private String name;
    @Size(max = 2000)
    private String description;
    private ProjectStatus status;
    private LocalDate startDate;
    private LocalDate deadline;

    public String getName() { return name; } public void setName(String v) { this.name = v; }
    public String getDescription() { return description; } public void setDescription(String v) { this.description = v; }
    public ProjectStatus getStatus() { return status; } public void setStatus(ProjectStatus v) { this.status = v; }
    public LocalDate getStartDate() { return startDate; } public void setStartDate(LocalDate v) { this.startDate = v; }
    public LocalDate getDeadline() { return deadline; } public void setDeadline(LocalDate v) { this.deadline = v; }
}
