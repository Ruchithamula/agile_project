package com.teamflow.dto.response;

import com.teamflow.enums.Role;

public class AuthResponse {
    private String accessToken;
    private String tokenType = "Bearer";
    private Long userId;
    private String username;
    private String email;
    private String fullName;
    private Role role;

    public AuthResponse() {}
    public AuthResponse(String accessToken, Long userId, String username, String email, String fullName, Role role) {
        this.accessToken = accessToken; this.userId = userId; this.username = username;
        this.email = email; this.fullName = fullName; this.role = role;
    }

    public static Builder builder() { return new Builder(); }
    public static class Builder {
        private final AuthResponse r = new AuthResponse();
        public Builder accessToken(String v) { r.accessToken = v; return this; }
        public Builder tokenType(String v)   { r.tokenType = v; return this; }
        public Builder userId(Long v)        { r.userId = v; return this; }
        public Builder username(String v)    { r.username = v; return this; }
        public Builder email(String v)       { r.email = v; return this; }
        public Builder fullName(String v)    { r.fullName = v; return this; }
        public Builder role(Role v)          { r.role = v; return this; }
        public AuthResponse build()          { return r; }
    }

    public String getAccessToken() { return accessToken; }
    public void setAccessToken(String v) { this.accessToken = v; }
    public String getTokenType() { return tokenType; }
    public Long getUserId() { return userId; }
    public void setUserId(Long v) { this.userId = v; }
    public String getUsername() { return username; }
    public void setUsername(String v) { this.username = v; }
    public String getEmail() { return email; }
    public void setEmail(String v) { this.email = v; }
    public String getFullName() { return fullName; }
    public void setFullName(String v) { this.fullName = v; }
    public Role getRole() { return role; }
    public void setRole(Role v) { this.role = v; }
}
