package com.teamflow.service;

import com.teamflow.dto.request.AddMemberRequest;
import com.teamflow.dto.request.ProjectRequest;
import com.teamflow.dto.response.PagedResponse;
import com.teamflow.dto.response.ProjectMemberResponse;
import com.teamflow.dto.response.ProjectResponse;
import com.teamflow.entity.Project;
import com.teamflow.entity.ProjectMember;
import com.teamflow.entity.User;
import com.teamflow.enums.ProjectStatus;
import com.teamflow.enums.Role;
import com.teamflow.exception.AccessDeniedException;
import com.teamflow.exception.BadRequestException;
import com.teamflow.exception.ConflictException;
import com.teamflow.exception.ResourceNotFoundException;
import com.teamflow.repository.*;
import com.teamflow.security.UserPrincipal;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class ProjectService {
    private static final Logger log = LoggerFactory.getLogger(ProjectService.class);
    private final ProjectRepository projectRepository;
    private final ProjectMemberRepository memberRepository;
    private final UserRepository userRepository;
    private final UserStoryRepository storyRepository;

    public ProjectService(ProjectRepository projectRepository, ProjectMemberRepository memberRepository,
                          UserRepository userRepository, UserStoryRepository storyRepository) {
        this.projectRepository = projectRepository; this.memberRepository = memberRepository;
        this.userRepository = userRepository; this.storyRepository = storyRepository;
    }

    @Transactional
    public ProjectResponse createProject(ProjectRequest req, UserPrincipal principal) {
        User owner = userRepository.findById(principal.getId()).orElseThrow(() -> new ResourceNotFoundException("User","id",principal.getId()));
        Project project = Project.builder().name(req.getName()).description(req.getDescription())
                .status(req.getStatus() != null ? req.getStatus() : ProjectStatus.PLANNING)
                .startDate(req.getStartDate()).deadline(req.getDeadline()).owner(owner).build();
        project = projectRepository.save(project);
        memberRepository.save(ProjectMember.builder().project(project).user(owner).projectRole(Role.ADMIN).build());
        log.info("Project '{}' created by '{}'", project.getName(), owner.getUsername());
        return enrich(project);
    }

    @Transactional(readOnly = true)
    public PagedResponse<ProjectResponse> getProjects(UserPrincipal principal, ProjectStatus status, Pageable pageable) {
        Page<Project> page = projectRepository.findAccessibleByUserIdAndStatus(principal.getId(), status, pageable);
        return PagedResponse.from(page.map(this::enrich));
    }

    @Transactional(readOnly = true)
    public ProjectResponse getProjectById(Long id, UserPrincipal principal) {
        Project project = projectRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Project","id",id));
        assertAccess(id, principal);
        return enrich(project);
    }

    @Transactional
    public ProjectResponse updateProject(Long id, ProjectRequest req, UserPrincipal principal) {
        Project project = projectRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Project","id",id));
        assertOwnerOrAdmin(project, principal);
        project.setName(req.getName());
        if (req.getDescription() != null) project.setDescription(req.getDescription());
        if (req.getStatus() != null) project.setStatus(req.getStatus());
        if (req.getStartDate() != null) project.setStartDate(req.getStartDate());
        if (req.getDeadline() != null) project.setDeadline(req.getDeadline());
        return enrich(projectRepository.save(project));
    }

    @Transactional
    public void deleteProject(Long id, UserPrincipal principal) {
        Project project = projectRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Project","id",id));
        assertOwnerOrAdmin(project, principal);
        projectRepository.delete(project);
    }

    @Transactional
    public ProjectMemberResponse addMember(Long projectId, AddMemberRequest req, UserPrincipal principal) {
        Project project = projectRepository.findById(projectId).orElseThrow(() -> new ResourceNotFoundException("Project","id",projectId));
        assertOwnerOrAdmin(project, principal);
        if (memberRepository.existsByProjectIdAndUserId(projectId, req.getUserId()))
            throw new ConflictException("User is already a member of this project");
        User user = userRepository.findById(req.getUserId()).orElseThrow(() -> new ResourceNotFoundException("User","id",req.getUserId()));
        return ProjectMemberResponse.from(memberRepository.save(ProjectMember.builder().project(project).user(user).projectRole(Role.MEMBER).build()));
    }

    @Transactional
    public void removeMember(Long projectId, Long userId, UserPrincipal principal) {
        Project project = projectRepository.findById(projectId).orElseThrow(() -> new ResourceNotFoundException("Project","id",projectId));
        assertOwnerOrAdmin(project, principal);
        if (project.getOwner().getId().equals(userId)) throw new BadRequestException("Cannot remove the project owner");
        if (!memberRepository.existsByProjectIdAndUserId(projectId, userId)) throw new ResourceNotFoundException("ProjectMember","userId",userId);
        memberRepository.deleteByProjectIdAndUserId(projectId, userId);
    }

    @Transactional(readOnly = true)
    public List<ProjectMemberResponse> getProjectMembers(Long projectId, UserPrincipal principal) {
        assertAccess(projectId, principal);
        return memberRepository.findByProjectId(projectId).stream().map(ProjectMemberResponse::from).toList();
    }

    private void assertAccess(Long projectId, UserPrincipal principal) {
        if (!projectRepository.isUserProjectMember(projectId, principal.getId()))
            throw new AccessDeniedException("You do not have access to this project");
    }

    private void assertOwnerOrAdmin(Project project, UserPrincipal principal) {
        boolean isOwner = project.getOwner().getId().equals(principal.getId());
        boolean isAdmin = principal.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        if (!isOwner && !isAdmin) throw new AccessDeniedException("Only the project owner or admin can perform this action");
    }

    private ProjectResponse enrich(Project project) {
        ProjectResponse r = ProjectResponse.from(project);
        r.setMembers(memberRepository.findByProjectId(project.getId()).stream().map(ProjectMemberResponse::from).toList());
        r.setStoryCount(storyRepository.countByProjectId(project.getId()));
        return r;
    }
}
