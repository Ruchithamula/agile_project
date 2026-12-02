package com.teamflow.service;

import com.teamflow.dto.request.ProjectRequest;
import com.teamflow.dto.response.ProjectResponse;
import com.teamflow.entity.Project;
import com.teamflow.entity.ProjectMember;
import com.teamflow.entity.User;
import com.teamflow.enums.ProjectStatus;
import com.teamflow.enums.Role;
import com.teamflow.exception.AccessDeniedException;
import com.teamflow.exception.ResourceNotFoundException;
import com.teamflow.repository.ProjectMemberRepository;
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
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.util.Collections;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("ProjectService unit tests")
class ProjectServiceTest {

    @Mock private ProjectRepository projectRepository;
    @Mock private ProjectMemberRepository memberRepository;
    @Mock private UserRepository userRepository;
    @Mock private UserStoryRepository storyRepository;
    @Mock private TaskRepository taskRepository;

    @InjectMocks
    private ProjectService projectService;

    private User owner;
    private UserPrincipal principal;
    private Project project;

    @BeforeEach
    void setUp() {
        owner = User.builder().id(1L).username("alice").email("alice@test.com")
                .role(Role.ADMIN).active(true).build();
        principal = new UserPrincipal(owner);
        project = Project.builder().id(10L).name("My Project")
                .status(ProjectStatus.ACTIVE).owner(owner).build();
    }

    @Test
    @DisplayName("createProject – saves project and adds owner as ADMIN member")
    void createProject_savesAndAddsMember() {
        ProjectRequest request = new ProjectRequest();
        request.setName("My Project");

        when(userRepository.findById(1L)).thenReturn(Optional.of(owner));
        when(projectRepository.save(any())).thenReturn(project);
        when(memberRepository.save(any())).thenReturn(ProjectMember.builder()
                .id(1L).project(project).user(owner).projectRole(Role.ADMIN).build());
        when(memberRepository.findByProjectId(10L)).thenReturn(Collections.emptyList());
        when(storyRepository.countByProjectId(10L)).thenReturn(0L);

        ProjectResponse response = projectService.createProject(request, principal);

        assertThat(response.getName()).isEqualTo("My Project");
        verify(memberRepository).save(any(ProjectMember.class));
    }

    @Test
    @DisplayName("getProjectById – throws AccessDeniedException when user not member")
    void getProjectById_notMember_throwsAccessDenied() {
        when(projectRepository.findById(10L)).thenReturn(Optional.of(project));
        when(projectRepository.isUserProjectMember(10L, 1L)).thenReturn(false);

        assertThatThrownBy(() -> projectService.getProjectById(10L, principal))
                .isInstanceOf(AccessDeniedException.class);
    }

    @Test
    @DisplayName("getProjectById – returns project when user is member")
    void getProjectById_member_returnsProject() {
        when(projectRepository.findById(10L)).thenReturn(Optional.of(project));
        when(projectRepository.isUserProjectMember(10L, 1L)).thenReturn(true);
        when(memberRepository.findByProjectId(10L)).thenReturn(Collections.emptyList());
        when(storyRepository.countByProjectId(10L)).thenReturn(2L);

        ProjectResponse response = projectService.getProjectById(10L, principal);
        assertThat(response.getId()).isEqualTo(10L);
        assertThat(response.getStoryCount()).isEqualTo(2L);
    }

    @Test
    @DisplayName("deleteProject – throws ResourceNotFoundException for missing project")
    void deleteProject_notFound_throws() {
        when(projectRepository.findById(99L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> projectService.deleteProject(99L, principal))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    @DisplayName("getProjects – delegates to repository with status filter")
    void getProjects_delegatesToRepository() {
        when(projectRepository.findAccessibleByUserIdAndStatus(eq(1L), isNull(), any()))
                .thenReturn(new PageImpl<>(Collections.emptyList()));

        var result = projectService.getProjects(principal, null, PageRequest.of(0, 10));
        assertThat(result.getTotalElements()).isZero();
    }
}
