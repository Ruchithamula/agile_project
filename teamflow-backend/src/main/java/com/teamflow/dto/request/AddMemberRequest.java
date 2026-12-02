package com.teamflow.dto.request;

import jakarta.validation.constraints.NotNull;

public class AddMemberRequest {
    @NotNull(message = "User ID is required")
    private Long userId;

    public Long getUserId() { return userId; } public void setUserId(Long v) { this.userId = v; }
}
