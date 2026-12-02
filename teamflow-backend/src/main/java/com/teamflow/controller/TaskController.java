package com.teamflow.controller;

import com.teamflow.dto.request.TaskRequest;
import com.teamflow.dto.request.TaskStatusUpdateRequest;
import com.teamflow.dto.response.*;
import com.teamflow.enums.Priority;
import com.teamflow.enums.TaskStatus;
import com.teamflow.security.UserPrincipal;
import com.teamflow.service.TaskService;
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
@Tag(name = "Tasks")
@SecurityRequirement(name = "bearerAuth")
public class TaskController {
    private final TaskService taskService;
    public TaskController(TaskService taskService) { this.taskService = taskService; }

    @PostMapping("/api/stories/{storyId}/tasks")
    public ResponseEntity<ApiResponse<TaskResponse>> create(@PathVariable Long storyId, @Valid @RequestBody TaskRequest req, @AuthenticationPrincipal UserPrincipal p) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("Task created", taskService.createTask(storyId, req, p)));
    }

    @GetMapping("/api/stories/{storyId}/tasks")
    public ResponseEntity<ApiResponse<PagedResponse<TaskResponse>>> getFiltered(@PathVariable Long storyId,
            @RequestParam(required=false) TaskStatus status, @RequestParam(required=false) Priority priority,
            @RequestParam(required=false) Long assignedUserId, @RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="20") int size, @AuthenticationPrincipal UserPrincipal p) {
        return ResponseEntity.ok(ApiResponse.success(taskService.getTasksByStoryFiltered(storyId, status, priority, assignedUserId, PageRequest.of(page, size), p)));
    }

    @GetMapping("/api/stories/{storyId}/tasks/all")
    public ResponseEntity<ApiResponse<List<TaskResponse>>> getAll(@PathVariable Long storyId, @AuthenticationPrincipal UserPrincipal p) {
        return ResponseEntity.ok(ApiResponse.success(taskService.getTasksByStory(storyId, p)));
    }

    @GetMapping("/api/tasks/{id}")
    public ResponseEntity<ApiResponse<TaskResponse>> getById(@PathVariable Long id, @AuthenticationPrincipal UserPrincipal p) {
        return ResponseEntity.ok(ApiResponse.success(taskService.getTaskById(id, p)));
    }

    @PutMapping("/api/tasks/{id}")
    public ResponseEntity<ApiResponse<TaskResponse>> update(@PathVariable Long id, @Valid @RequestBody TaskRequest req, @AuthenticationPrincipal UserPrincipal p) {
        return ResponseEntity.ok(ApiResponse.success("Task updated", taskService.updateTask(id, req, p)));
    }

    @PatchMapping("/api/tasks/{id}/status")
    public ResponseEntity<ApiResponse<TaskResponse>> updateStatus(@PathVariable Long id, @Valid @RequestBody TaskStatusUpdateRequest req, @AuthenticationPrincipal UserPrincipal p) {
        return ResponseEntity.ok(ApiResponse.success("Status updated", taskService.updateTaskStatus(id, req, p)));
    }

    @DeleteMapping("/api/tasks/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id, @AuthenticationPrincipal UserPrincipal p) {
        taskService.deleteTask(id, p);
        return ResponseEntity.ok(ApiResponse.success("Task deleted", null));
    }

    @GetMapping("/api/tasks/my-tasks")
    public ResponseEntity<ApiResponse<PagedResponse<TaskResponse>>> myTasks(@RequestParam(required=false) TaskStatus status,
            @RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="20") int size, @AuthenticationPrincipal UserPrincipal p) {
        return ResponseEntity.ok(ApiResponse.success(taskService.getMyTasks(p, status, PageRequest.of(page, size))));
    }
}
