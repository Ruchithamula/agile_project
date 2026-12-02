package com.teamflow.service;

import com.teamflow.dto.request.TaskRequest;
import com.teamflow.dto.request.TaskStatusUpdateRequest;
import com.teamflow.dto.response.TaskResponse;
import com.teamflow.entity.Project;
import com.teamflow.entity.Task;
import com.teamflow.entity.User;
import com.teamflow.entity.UserStory;
import com.teamflow.enums.Priority;
import com.teamflow.enums.Role;
import com.teamflow.enums.TaskStatus;
import com.teamflow.exception.AccessDeniedException;
import com.teamflow.repository.ProjectRepository;
import com.teamflow.repository.TaskRepository;
import com.teamflow.repository.UserRepository;
import com.teamflow.repository.UserStoryRepository;
import com.teamflow.security.UserPrincipal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("TaskService unit tests")
class TaskServiceTest {

    @Mock private TaskRepository taskRepository;
    @Mock private UserStoryRepository storyRepository;
    @Mock private ProjectRepository projectRepository;
    @Mock private UserRepository userRepository;

    @InjectMocks
    private TaskService taskService;

    private User user;
    private UserPrincipal principal;
    private Project project;
    private UserStory story;
    private Task task;

    @BeforeEach
    void setUp() {
        user = User.builder().id(1L).username("alice").email("a@a.com")
                .role(Role.ADMIN).active(true).build();
        principal = new UserPrincipal(user);
        project = Project.builder().id(10L).name("P1").owner(user).build();
        story = UserStory.builder().id(5L).title("Story 1").project(project).build();
        task = Task.builder().id(100L).title("Task A").status(TaskStatus.TODO)
                .priority(Priority.MEDIUM).userStory(story).build();
    }

    @Test
    @DisplayName("createTask – saves task with correct defaults")
    void createTask_savesWithDefaults() {
        TaskRequest request = new TaskRequest();
        request.setTitle("Task A");

        when(storyRepository.findById(5L)).thenReturn(Optional.of(story));
        when(projectRepository.isUserProjectMember(10L, 1L)).thenReturn(true);
        when(taskRepository.save(any())).thenReturn(task);

        TaskResponse response = taskService.createTask(5L, request, principal);

        assertThat(response.getTitle()).isEqualTo("Task A");
        assertThat(response.getStatus()).isEqualTo(TaskStatus.TODO);
        verify(taskRepository).save(any(Task.class));
    }

    @Test
    @DisplayName("createTask – throws AccessDeniedException when not project member")
    void createTask_notMember_throws() {
        TaskRequest request = new TaskRequest();
        request.setTitle("Task A");

        when(storyRepository.findById(5L)).thenReturn(Optional.of(story));
        when(projectRepository.isUserProjectMember(10L, 1L)).thenReturn(false);

        assertThatThrownBy(() -> taskService.createTask(5L, request, principal))
                .isInstanceOf(AccessDeniedException.class);
    }

    @Test
    @DisplayName("updateTaskStatus – changes status correctly")
    void updateTaskStatus_changesStatus() {
        TaskStatusUpdateRequest req = new TaskStatusUpdateRequest();
        req.setStatus(TaskStatus.IN_PROGRESS);

        when(taskRepository.findById(100L)).thenReturn(Optional.of(task));
        when(projectRepository.isUserProjectMember(10L, 1L)).thenReturn(true);
        when(taskRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        TaskResponse response = taskService.updateTaskStatus(100L, req, principal);
        assertThat(response.getStatus()).isEqualTo(TaskStatus.IN_PROGRESS);
    }

    @Test
    @DisplayName("getTaskById – returns overdue=true for past due tasks")
    void getTaskById_overdueFlag() {
        task.setDueDate(LocalDate.now().minusDays(2));
        task.setStatus(TaskStatus.TODO);

        when(taskRepository.findById(100L)).thenReturn(Optional.of(task));
        when(projectRepository.isUserProjectMember(10L, 1L)).thenReturn(true);

        TaskResponse response = taskService.getTaskById(100L, principal);
        assertThat(response.isOverdue()).isTrue();
    }

    @Test
    @DisplayName("getTaskById – overdue=false for completed tasks regardless of due date")
    void getTaskById_completedNotOverdue() {
        task.setDueDate(LocalDate.now().minusDays(2));
        task.setStatus(TaskStatus.COMPLETED);

        when(taskRepository.findById(100L)).thenReturn(Optional.of(task));
        when(projectRepository.isUserProjectMember(10L, 1L)).thenReturn(true);

        TaskResponse response = taskService.getTaskById(100L, principal);
        assertThat(response.isOverdue()).isFalse();
    }
}
