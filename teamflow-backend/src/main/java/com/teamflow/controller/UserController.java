package com.teamflow.controller;

import com.teamflow.dto.request.UpdateProfileRequest;
import com.teamflow.dto.response.ApiResponse;
import com.teamflow.dto.response.UserResponse;
import com.teamflow.enums.Role;
import com.teamflow.security.UserPrincipal;
import com.teamflow.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/users")
@Tag(name = "Users")
@SecurityRequirement(name = "bearerAuth")
public class UserController {
    private final UserService userService;
    public UserController(UserService userService) { this.userService = userService; }

    @GetMapping("/me")
    @Operation(summary = "Get current user")
    public ResponseEntity<ApiResponse<UserResponse>> getMe(@AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.success(userService.getCurrentUser(principal)));
    }

    @PutMapping("/me")
    @Operation(summary = "Update profile")
    public ResponseEntity<ApiResponse<UserResponse>> updateMe(@AuthenticationPrincipal UserPrincipal principal, @Valid @RequestBody UpdateProfileRequest req) {
        return ResponseEntity.ok(ApiResponse.success("Profile updated", userService.updateProfile(principal.getId(), req, principal)));
    }

    @GetMapping
    @Operation(summary = "Get all users")
    public ResponseEntity<ApiResponse<List<UserResponse>>> getAll(@AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.success(userService.getAllUsers(principal)));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get user by ID")
    public ResponseEntity<ApiResponse<UserResponse>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(userService.getUserById(id)));
    }

    @PatchMapping("/{id}/role")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update user role (Admin only)")
    public ResponseEntity<ApiResponse<Void>> updateRole(@PathVariable Long id, @RequestParam Role role, @AuthenticationPrincipal UserPrincipal principal) {
        userService.updateUserRole(id, role, principal);
        return ResponseEntity.ok(ApiResponse.success("Role updated", null));
    }

    @GetMapping("/not-in-project/{projectId}")
    @Operation(summary = "Users not in project")
    public ResponseEntity<ApiResponse<List<UserResponse>>> notInProject(@PathVariable Long projectId) {
        return ResponseEntity.ok(ApiResponse.success(userService.getUsersNotInProject(projectId)));
    }
}
