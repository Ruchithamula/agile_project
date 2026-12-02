package com.teamflow.service;

import com.teamflow.dto.response.DashboardResponse;
import com.teamflow.dto.response.TaskResponse;
import com.teamflow.entity.Project;
import com.teamflow.entity.UserStory;
import com.teamflow.enums.ProjectStatus;
import com.teamflow.enums.TaskStatus;
import com.teamflow.repository.*;
import com.teamflow.security.UserPrincipal;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
public class DashboardService {
    private final ProjectRepository projectRepository;
    private final UserStoryRepository storyRepository;
    private final TaskRepository taskRepository;
    private final NotificationRepository notificationRepository;

    public DashboardService(ProjectRepository projectRepository, UserStoryRepository storyRepository,
                            TaskRepository taskRepository, NotificationRepository notificationRepository) {
        this.projectRepository = projectRepository; this.storyRepository = storyRepository;
        this.taskRepository = taskRepository; this.notificationRepository = notificationRepository;
    }

    @Transactional(readOnly = true)
    public DashboardResponse getDashboard(UserPrincipal principal) {
        Long userId = principal.getId();
        List<Project> projects = projectRepository.findAllAccessibleByUserId(userId);
        List<Long> projectIds = projects.stream().map(Project::getId).toList();

        long totalProjects = projects.size();
        long activeProjects  = projects.stream().filter(p -> p.getStatus() == ProjectStatus.ACTIVE).count();
        long planningProjects= projects.stream().filter(p -> p.getStatus() == ProjectStatus.PLANNING).count();
        long completedProjects=projects.stream().filter(p -> p.getStatus() == ProjectStatus.COMPLETED).count();
        long onHoldProjects  = projects.stream().filter(p -> p.getStatus() == ProjectStatus.ON_HOLD).count();
        long totalStories    = projectIds.isEmpty() ? 0 : storyRepository.countByProjectIds(projectIds);
        long totalTasks      = taskRepository.countAccessibleTasks(userId);
        long completedTasks  = taskRepository.countAccessibleTasksByStatus(userId, TaskStatus.COMPLETED);
        long inProgressTasks = taskRepository.countAccessibleTasksByStatus(userId, TaskStatus.IN_PROGRESS);
        long reviewTasks     = taskRepository.countAccessibleTasksByStatus(userId, TaskStatus.REVIEW);
        long overdueTasks    = taskRepository.countOverdueTasks(userId, LocalDate.now());
        long pendingTasks    = totalTasks - completedTasks;
        double pct = totalTasks > 0 ? Math.round((completedTasks * 100.0 / totalTasks) * 10.0) / 10.0 : 0.0;
        long unread = notificationRepository.countUnreadByUserId(userId);

        List<TaskResponse> myTasks = taskRepository.findPendingTasksForUser(userId).stream().limit(10).map(TaskResponse::from).toList();
        List<TaskResponse> recent  = taskRepository.findAssignedToUser(userId, null, PageRequest.of(0,10)).getContent().stream().map(TaskResponse::from).toList();

        List<DashboardResponse.ProjectSummary> summaries = new ArrayList<>();
        for (Project p : projects) {
            List<Long> sids = p.getUserStories().stream().map(UserStory::getId).toList();
            long pt = sids.isEmpty() ? 0 : taskRepository.countByStoryIds(sids);
            long pd = sids.isEmpty() ? 0 : taskRepository.countByStoryIdsAndStatus(sids, TaskStatus.COMPLETED);
            summaries.add(DashboardResponse.ProjectSummary.builder().projectId(p.getId()).projectName(p.getName())
                    .projectStatus(p.getStatus().name()).totalTasks(pt).completedTasks(pd)
                    .completionPercent(pt > 0 ? Math.round((pd * 100.0 / pt) * 10.0) / 10.0 : 0.0).build());
        }

        return DashboardResponse.builder().totalProjects(totalProjects).activeProjects(activeProjects)
                .planningProjects(planningProjects).completedProjects(completedProjects).onHoldProjects(onHoldProjects)
                .totalStories(totalStories).totalTasks(totalTasks).completedTasks(completedTasks)
                .pendingTasks(pendingTasks).inProgressTasks(inProgressTasks).reviewTasks(reviewTasks)
                .overdueTasks(overdueTasks).taskCompletionPercent(pct).unreadNotifications(unread)
                .myPendingTasks(myTasks).recentTasks(recent).projectSummaries(summaries).build();
    }
}
