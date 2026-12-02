package com.teamflow.dto.response;

import java.util.List;

public class DashboardResponse {
    private long totalProjects; private long activeProjects; private long planningProjects;
    private long completedProjects; private long onHoldProjects; private long totalStories;
    private long totalTasks; private long completedTasks; private long pendingTasks;
    private long inProgressTasks; private long reviewTasks; private long overdueTasks;
    private double taskCompletionPercent; private long unreadNotifications;
    private List<TaskResponse> myPendingTasks; private List<TaskResponse> recentTasks;
    private List<ProjectSummary> projectSummaries;

    public DashboardResponse() {}

    public static class ProjectSummary {
        private Long projectId; private String projectName; private String projectStatus;
        private long totalTasks; private long completedTasks; private double completionPercent;
        public ProjectSummary() {}
        public static Builder builder() { return new Builder(); }
        public static class Builder {
            private final ProjectSummary s = new ProjectSummary();
            public Builder projectId(Long v) { s.projectId = v; return this; }
            public Builder projectName(String v) { s.projectName = v; return this; }
            public Builder projectStatus(String v) { s.projectStatus = v; return this; }
            public Builder totalTasks(long v) { s.totalTasks = v; return this; }
            public Builder completedTasks(long v) { s.completedTasks = v; return this; }
            public Builder completionPercent(double v) { s.completionPercent = v; return this; }
            public ProjectSummary build() { return s; }
        }
        public Long getProjectId() { return projectId; } public String getProjectName() { return projectName; }
        public String getProjectStatus() { return projectStatus; } public long getTotalTasks() { return totalTasks; }
        public long getCompletedTasks() { return completedTasks; } public double getCompletionPercent() { return completionPercent; }
    }

    public static Builder builder() { return new Builder(); }
    public static class Builder {
        private final DashboardResponse d = new DashboardResponse();
        public Builder totalProjects(long v)         { d.totalProjects = v; return this; }
        public Builder activeProjects(long v)        { d.activeProjects = v; return this; }
        public Builder planningProjects(long v)      { d.planningProjects = v; return this; }
        public Builder completedProjects(long v)     { d.completedProjects = v; return this; }
        public Builder onHoldProjects(long v)        { d.onHoldProjects = v; return this; }
        public Builder totalStories(long v)          { d.totalStories = v; return this; }
        public Builder totalTasks(long v)            { d.totalTasks = v; return this; }
        public Builder completedTasks(long v)        { d.completedTasks = v; return this; }
        public Builder pendingTasks(long v)          { d.pendingTasks = v; return this; }
        public Builder inProgressTasks(long v)       { d.inProgressTasks = v; return this; }
        public Builder reviewTasks(long v)           { d.reviewTasks = v; return this; }
        public Builder overdueTasks(long v)          { d.overdueTasks = v; return this; }
        public Builder taskCompletionPercent(double v){ d.taskCompletionPercent = v; return this; }
        public Builder unreadNotifications(long v)   { d.unreadNotifications = v; return this; }
        public Builder myPendingTasks(List<TaskResponse> v) { d.myPendingTasks = v; return this; }
        public Builder recentTasks(List<TaskResponse> v)    { d.recentTasks = v; return this; }
        public Builder projectSummaries(List<ProjectSummary> v) { d.projectSummaries = v; return this; }
        public DashboardResponse build() { return d; }
    }

    public long getTotalProjects() { return totalProjects; } public long getActiveProjects() { return activeProjects; }
    public long getPlanningProjects() { return planningProjects; } public long getCompletedProjects() { return completedProjects; }
    public long getOnHoldProjects() { return onHoldProjects; } public long getTotalStories() { return totalStories; }
    public long getTotalTasks() { return totalTasks; } public long getCompletedTasks() { return completedTasks; }
    public long getPendingTasks() { return pendingTasks; } public long getInProgressTasks() { return inProgressTasks; }
    public long getReviewTasks() { return reviewTasks; } public long getOverdueTasks() { return overdueTasks; }
    public double getTaskCompletionPercent() { return taskCompletionPercent; }
    public long getUnreadNotifications() { return unreadNotifications; }
    public List<TaskResponse> getMyPendingTasks() { return myPendingTasks; }
    public List<TaskResponse> getRecentTasks() { return recentTasks; }
    public List<ProjectSummary> getProjectSummaries() { return projectSummaries; }
}
