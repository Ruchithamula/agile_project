package com.teamflow.dto.response;

import com.teamflow.entity.ProjectMember;
import com.teamflow.enums.Role;
import java.time.LocalDateTime;

public class ProjectMemberResponse {
    private Long id; private Long userId; private String username; private String fullName;
    private String email; private String avatarUrl; private Role projectRole; private LocalDateTime joinedAt;

    public ProjectMemberResponse() {}
    public static ProjectMemberResponse from(ProjectMember pm) {
        ProjectMemberResponse r = new ProjectMemberResponse();
        r.id = pm.getId(); r.userId = pm.getUser().getId(); r.username = pm.getUser().getUsername();
        r.fullName = pm.getUser().getFullName(); r.email = pm.getUser().getEmail();
        r.avatarUrl = pm.getUser().getAvatarUrl(); r.projectRole = pm.getProjectRole(); r.joinedAt = pm.getJoinedAt();
        return r;
    }
    public Long getId() { return id; } public Long getUserId() { return userId; }
    public String getUsername() { return username; } public String getFullName() { return fullName; }
    public String getEmail() { return email; } public String getAvatarUrl() { return avatarUrl; }
    public Role getProjectRole() { return projectRole; } public LocalDateTime getJoinedAt() { return joinedAt; }
}
