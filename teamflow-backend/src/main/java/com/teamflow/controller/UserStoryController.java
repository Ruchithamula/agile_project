package com.teamflow.controller;

import com.teamflow.dto.request.UserStoryRequest;
import com.teamflow.dto.response.*;
import com.teamflow.enums.Priority;
import com.teamflow.enums.StoryStatus;
import com.teamflow.security.UserPrincipal;
import com.teamflow.service.UserStoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.*;
import org.springframework.http.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@Tag(name = "User Stories")
@SecurityRequirement(name = "bearerAuth")
public class UserStoryController {
    private final UserStoryService storyService;
    public UserStoryController(UserStoryService storyService) { this.storyService = storyService; }

    @PostMapping("/api/projects/{projectId}/stories")
    @Operation(summary = "Create story")
    public ResponseEntity<ApiResponse<UserStoryResponse>> create(@PathVariable Long projectId, @Valid @RequestBody UserStoryRequest req, @AuthenticationPrincipal UserPrincipal p) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("Story created", storyService.createStory(projectId, req, p)));
    }

    @GetMapping("/api/projects/{projectId}/stories")
    @Operation(summary = "Get stories (paginated)")
    public ResponseEntity<ApiResponse<PagedResponse<UserStoryResponse>>> getByProject(@PathVariable Long projectId,
            @RequestParam(required=false) StoryStatus status, @RequestParam(required=false) Priority priority,
            @RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="20") int size, @AuthenticationPrincipal UserPrincipal p) {
        return ResponseEntity.ok(ApiResponse.success(storyService.getStoriesByProject(projectId, status, priority, PageRequest.of(page, size, Sort.by("createdAt").descending()), p)));
    }

    @GetMapping("/api/projects/{projectId}/stories/all")
    @Operation(summary = "Get all stories (no pagination)")
    public ResponseEntity<ApiResponse<List<UserStoryResponse>>> getAllByProject(@PathVariable Long projectId, @AuthenticationPrincipal UserPrincipal p) {
        return ResponseEntity.ok(ApiResponse.success(storyService.getAllStoriesByProject(projectId, p)));
    }

    @GetMapping("/api/stories/{id}")
    @Operation(summary = "Get story by ID")
    public ResponseEntity<ApiResponse<UserStoryResponse>> getById(@PathVariable Long id, @AuthenticationPrincipal UserPrincipal p) {
        return ResponseEntity.ok(ApiResponse.success(storyService.getStoryById(id, p)));
    }

    @PutMapping("/api/stories/{id}")
    @Operation(summary = "Update story")
    public ResponseEntity<ApiResponse<UserStoryResponse>> update(@PathVariable Long id, @Valid @RequestBody UserStoryRequest req, @AuthenticationPrincipal UserPrincipal p) {
        return ResponseEntity.ok(ApiResponse.success("Story updated", storyService.updateStory(id, req, p)));
    }

    @DeleteMapping("/api/stories/{id}")
    @Operation(summary = "Delete story")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id, @AuthenticationPrincipal UserPrincipal p) {
        storyService.deleteStory(id, p);
        return ResponseEntity.ok(ApiResponse.success("Story deleted", null));
    }
}
