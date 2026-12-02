package com.teamflow.dto.request;

import jakarta.validation.constraints.Size;

public class UpdateProfileRequest {
    @Size(max = 100) private String fullName;
    @Size(max = 500) private String bio;
    @Size(max = 500) private String avatarUrl;
    private String currentPassword;
    @Size(min = 6, max = 100) private String newPassword;

    public String getFullName() { return fullName; } public void setFullName(String v) { this.fullName = v; }
    public String getBio() { return bio; } public void setBio(String v) { this.bio = v; }
    public String getAvatarUrl() { return avatarUrl; } public void setAvatarUrl(String v) { this.avatarUrl = v; }
    public String getCurrentPassword() { return currentPassword; } public void setCurrentPassword(String v) { this.currentPassword = v; }
    public String getNewPassword() { return newPassword; } public void setNewPassword(String v) { this.newPassword = v; }
}
