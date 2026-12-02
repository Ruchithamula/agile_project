package com.teamflow.service;

import com.teamflow.dto.request.UserStoryRequest;
import com.teamflow.dto.response.PagedResponse;
import com.teamflow.dto.response.UserStoryResponse;
import com.teamflow.entity.Project;
import com.teamflow.entity.UserStory;
import com.teamflow.enums.Priority;
import com.teamflow.enums.StoryStatus;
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
public class UserStoryService {
    private static final Logger log = LoggerFactory.getLogger(UserStoryService.class);
    private final UserStoryRepository storyRepository;
    private final ProjectRepository projectRepository;
    private final TaskRepository taskRepository;

    public UserStoryService(UserStoryRepository storyRepository, ProjectRepository projectRepository, TaskRepository taskRepository) {
        this.storyRepository = storyRepository; this.projectRepository = projectRepository; this.taskRepository = taskRepository;
    }

    @Transactional
    public UserStoryResponse createStory(Long projectId, UserStoryRequest req, UserPrincipal principal) {
        Project project = projectRepository.findById(projectId).orElseThrow(() -> new ResourceNotFoundException("Project","id",projectId));
        assertAccess(projectId, principal);
        UserStory story = UserStory.builder().title(req.getTitle()).description(req.getDescription())
                .priority(req.getPriority() != null ? req.getPriority() : Priority.MEDIUM)
                .status(req.getStatus() != null ? req.getStatus() : StoryStatus.BACKLOG)
                .project(project).build();
        return enrich(storyRepository.save(story));
    }

    @Transactional(readOnly = true)
    public PagedResponse<UserStoryResponse> getStoriesByProject(Long projectId, StoryStatus status, Priority priority, Pageable pageable, UserPrincipal principal) {
        assertAccess(projectId, principal);
        return PagedResponse.from(storyRepository.findByProjectIdFiltered(projectId, status, priority, pageable).map(this::enrich));
    }

    @Transactional(readOnly = true)
    public List<UserStoryResponse> getAllStoriesByProject(Long projectId, UserPrincipal principal) {
        assertAccess(projectId, principal);
        return storyRepository.findByProjectIdOrderByCreatedAtDesc(projectId).stream().map(this::enrich).toList();
    }

    @Transactional(readOnly = true)
    public UserStoryResponse getStoryById(Long id, UserPrincipal principal) {
        UserStory story = find(id);
        assertAccess(story.getProject().getId(), principal);
        return enrich(story);
    }

    @Transactional
    public UserStoryResponse updateStory(Long id, UserStoryRequest req, UserPrincipal principal) {
        UserStory story = find(id);
        assertAccess(story.getProject().getId(), principal);
        story.setTitle(req.getTitle());
        if (req.getDescription() != null) story.setDescription(req.getDescription());
        if (req.getPriority() != null) story.setPriority(req.getPriority());
        if (req.getStatus() != null) story.setStatus(req.getStatus());
        return enrich(storyRepository.save(story));
    }

    @Transactional
    public void deleteStory(Long id, UserPrincipal principal) {
        UserStory story = find(id);
        boolean isOwner = story.getProject().getOwner().getId().equals(principal.getId());
        boolean isAdmin = principal.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        if (!isOwner && !isAdmin) throw new AccessDeniedException("Only the project owner or admin can delete stories");
        storyRepository.delete(story);
    }

    private UserStory find(Long id) { return storyRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("UserStory","id",id)); }
    private void assertAccess(Long projectId, UserPrincipal principal) {
        if (!projectRepository.isUserProjectMember(projectId, principal.getId())) throw new AccessDeniedException("You do not have access to this project");
    }
    private UserStoryResponse enrich(UserStory s) {
        UserStoryResponse r = UserStoryResponse.from(s);
        r.setTaskCount(taskRepository.countByUserStoryId(s.getId()));
        r.setCompletedTaskCount(taskRepository.countByUserStoryIdAndStatus(s.getId(), TaskStatus.COMPLETED));
        return r;
    }
}
