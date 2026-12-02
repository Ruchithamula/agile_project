package com.teamflow.service;

import com.teamflow.dto.request.TaskRequest;
import com.teamflow.dto.request.TaskStatusUpdateRequest;
import com.teamflow.dto.response.PagedResponse;
import com.teamflow.dto.response.TaskResponse;
import com.teamflow.entity.Task;
import com.teamflow.entity.User;
import com.teamflow.entity.UserStory;
import com.teamflow.enums.Priority;
import com.teamflow.enums.TaskStatus;
import com.teamflow.exception.AccessDeniedException;
import com.teamflow.exception.ResourceNotFoundException;
import com.teamflow.repository.*;
import com.teamflow.security.UserPrincipal;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class TaskService {
    private static final Logger log = LoggerFactory.getLogger(TaskService.class);
    private final TaskRepository taskRepository;
    private final UserStoryRepository storyRepository;
    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;

    public TaskService(TaskRepository taskRepository, UserStoryRepository storyRepository,
                       ProjectRepository projectRepository, UserRepository userRepository) {
        this.taskRepository = taskRepository; this.storyRepository = storyRepository;
        this.projectRepository = projectRepository; this.userRepository = userRepository;
    }

    @Transactional
    public TaskResponse createTask(Long storyId, TaskRequest req, UserPrincipal principal) {
        UserStory story = findStory(storyId);
        assertAccess(story.getProject().getId(), principal);
        User assignedUser = null;
        if (req.getAssignedUserId() != null) {
            assignedUser = userRepository.findById(req.getAssignedUserId()).orElseThrow(() -> new ResourceNotFoundException("User","id",req.getAssignedUserId()));
            if (!projectRepository.isUserProjectMember(story.getProject().getId(), req.getAssignedUserId()))
                throw new AccessDeniedException("Assigned user is not a project member");
        }
        Task task = Task.builder().title(req.getTitle()).description(req.getDescription())
                .priority(req.getPriority() != null ? req.getPriority() : Priority.MEDIUM)
                .status(req.getStatus() != null ? req.getStatus() : TaskStatus.TODO)
                .dueDate(req.getDueDate()).userStory(story).assignedUser(assignedUser).build();
        return TaskResponse.from(taskRepository.save(task));
    }

    @Transactional(readOnly = true)
    public List<TaskResponse> getTasksByStory(Long storyId, UserPrincipal principal) {
        UserStory story = findStory(storyId);
        assertAccess(story.getProject().getId(), principal);
        return taskRepository.findByUserStoryIdOrderByCreatedAtDesc(storyId).stream().map(TaskResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public PagedResponse<TaskResponse> getTasksByStoryFiltered(Long storyId, TaskStatus status, Priority priority, Long assignedUserId, Pageable pageable, UserPrincipal principal) {
        UserStory story = findStory(storyId);
        assertAccess(story.getProject().getId(), principal);
        return PagedResponse.from(taskRepository.findByStoryIdFiltered(storyId, status, priority, assignedUserId, pageable).map(TaskResponse::from));
    }

    @Transactional(readOnly = true)
    public TaskResponse getTaskById(Long id, UserPrincipal principal) {
        Task task = findTask(id);
        assertAccess(task.getUserStory().getProject().getId(), principal);
        return TaskResponse.from(task);
    }

    @Transactional
    public TaskResponse updateTask(Long id, TaskRequest req, UserPrincipal principal) {
        Task task = findTask(id);
        assertAccess(task.getUserStory().getProject().getId(), principal);
        task.setTitle(req.getTitle());
        if (req.getDescription() != null) task.setDescription(req.getDescription());
        if (req.getPriority() != null) task.setPriority(req.getPriority());
        if (req.getStatus() != null) task.setStatus(req.getStatus());
        if (req.getDueDate() != null) task.setDueDate(req.getDueDate());
        if (req.getAssignedUserId() != null) {
            User u = userRepository.findById(req.getAssignedUserId()).orElseThrow(() -> new ResourceNotFoundException("User","id",req.getAssignedUserId()));
            task.setAssignedUser(u);
        } else { task.setAssignedUser(null); }
        return TaskResponse.from(taskRepository.save(task));
    }

    @Transactional
    public TaskResponse updateTaskStatus(Long id, TaskStatusUpdateRequest req, UserPrincipal principal) {
        Task task = findTask(id);
        assertAccess(task.getUserStory().getProject().getId(), principal);
        task.setStatus(req.getStatus());
        return TaskResponse.from(taskRepository.save(task));
    }

    @Transactional
    public void deleteTask(Long id, UserPrincipal principal) {
        Task task = findTask(id);
        assertAccess(task.getUserStory().getProject().getId(), principal);
        taskRepository.delete(task);
    }

    @Transactional(readOnly = true)
    public PagedResponse<TaskResponse> getMyTasks(UserPrincipal principal, TaskStatus status, Pageable pageable) {
        return PagedResponse.from(taskRepository.findAssignedToUser(principal.getId(), status, pageable).map(TaskResponse::from));
    }

    private Task findTask(Long id) { return taskRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Task","id",id)); }
    private UserStory findStory(Long id) { return storyRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("UserStory","id",id)); }
    private void assertAccess(Long projectId, UserPrincipal principal) {
        if (!projectRepository.isUserProjectMember(projectId, principal.getId())) throw new AccessDeniedException("You do not have access to this project");
    }
}
