package com.teamflow.dto.response;

import com.teamflow.entity.User;
import com.teamflow.enums.Role;
import java.time.LocalDateTime;

public class UserResponse {
    private Long id; private String username; private String email; private String fullName;
    private Role role; private String bio; private String avatarUrl; private boolean active; private LocalDateTime createdAt;

    public UserResponse() {}
    public static UserResponse from(User u) {
        UserResponse r = new UserResponse();
        r.id = u.getId(); r.username = u.getUsername(); r.email = u.getEmail();
        r.fullName = u.getFullName(); r.role = u.getRole(); r.bio = u.getBio();
        r.avatarUrl = u.getAvatarUrl(); r.active = u.isActive(); r.createdAt = u.getCreatedAt();
        return r;
    }
    public Long getId() { return id; }
    public String getUsername() { return username; }
    public String getEmail() { return email; }
    public String getFullName() { return fullName; }
    public Role getRole() { return role; }
    public String getBio() { return bio; }
    public String getAvatarUrl() { return avatarUrl; }
    public boolean isActive() { return active; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setFullName(String v) { this.fullName = v; }
    public void setBio(String v) { this.bio = v; }
    public void setAvatarUrl(String v) { this.avatarUrl = v; }
}
