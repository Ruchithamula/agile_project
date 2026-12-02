# TeamFlow – API Documentation

> **Live docs:** Start the backend and visit http://localhost:8080/swagger-ui/index.html  
> All endpoints under `/api/**` (except `/api/auth/**`) require `Authorization: Bearer <token>`.

---

## Authentication

### POST /api/auth/register

Register a new user. The first registered user is automatically assigned the ADMIN role.

**Request Body**
```json
{
  "username": "alice",
  "email": "alice@example.com",
  "password": "mypassword",
  "fullName": "Alice Smith"
}
```

**Response 201**
```json
{
  "success": true,
  "message": "User registered successfully",
  "data": {
    "accessToken": "eyJhbG...",
    "tokenType": "Bearer",
    "userId": 1,
    "username": "alice",
    "email": "alice@example.com",
    "fullName": "Alice Smith",
    "role": "ADMIN"
  }
}
```

**Errors:** 400 (validation), 409 (username/email taken)

---

### POST /api/auth/login

**Request Body**
```json
{ "usernameOrEmail": "alice", "password": "mypassword" }
```

**Response 200** – same shape as register response.

**Errors:** 401 (bad credentials), 400 (validation)

---

## Users

### GET /api/users/me
Returns the current authenticated user's profile.

### PUT /api/users/me
Update profile (fullName, bio, avatarUrl, password change).

**Request Body**
```json
{
  "fullName": "Alice Johnson",
  "bio": "Full-stack developer",
  "currentPassword": "old",
  "newPassword": "new123"
}
```

### GET /api/users
Returns all active users (used for member assignment dropdowns).

### GET /api/users/{id}
Returns a specific user by ID.

### PATCH /api/users/{id}/role?role=ADMIN
Change a user's role (Admin only).

### GET /api/users/not-in-project/{projectId}
Returns users who are not yet members of the specified project.

---

## Projects

### POST /api/projects
Create a new project. Creator is automatically added as an ADMIN member.

**Request Body**
```json
{
  "name": "Website Redesign",
  "description": "Redesign the company website",
  "status": "PLANNING",
  "startDate": "2024-01-15",
  "deadline": "2024-06-30"
}
```

### GET /api/projects
Get accessible projects (paginated).

**Query Params:** `page`, `size`, `sortBy`, `sortDir`, `status`

**Response 200**
```json
{
  "success": true,
  "data": {
    "content": [ { "id": 1, "name": "...", "status": "ACTIVE", "members": [...], "storyCount": 5 } ],
    "page": 0, "size": 10, "totalElements": 1, "totalPages": 1
  }
}
```

### GET /api/projects/{id}
Get a single project with members and story count.

### PUT /api/projects/{id}
Update project (owner or admin only).

### DELETE /api/projects/{id}
Delete project and all its stories/tasks (owner or admin only).

### GET /api/projects/{id}/members
List project members.

### POST /api/projects/{id}/members
Add a member.
```json
{ "userId": 5 }
```

### DELETE /api/projects/{id}/members/{userId}
Remove a member (cannot remove owner).

---

## User Stories

### POST /api/projects/{projectId}/stories

**Request Body**
```json
{
  "title": "As a user, I want to log in",
  "description": "...",
  "priority": "HIGH",
  "status": "BACKLOG"
}
```

### GET /api/projects/{projectId}/stories
Paginated, filterable by `status` and `priority`.

### GET /api/projects/{projectId}/stories/all
All stories without pagination (used by Kanban).

### GET /api/stories/{id}
Get single story with task counts.

### PUT /api/stories/{id}
Update story.

### DELETE /api/stories/{id}
Delete story and all tasks (owner/admin only).

---

## Tasks

### POST /api/stories/{storyId}/tasks

**Request Body**
```json
{
  "title": "Build login form",
  "description": "...",
  "priority": "HIGH",
  "status": "TODO",
  "dueDate": "2024-02-28",
  "assignedUserId": 3
}
```

### GET /api/stories/{storyId}/tasks
Paginated, filterable by `status`, `priority`, `assignedUserId`.

### GET /api/stories/{storyId}/tasks/all
All tasks without pagination.

### GET /api/tasks/{id}
Single task. Response includes `overdue: true/false`.

### PUT /api/tasks/{id}
Full update of a task.

### PATCH /api/tasks/{id}/status
Update only the task status (used by Kanban drag-and-drop).
```json
{ "status": "IN_PROGRESS" }
```

### DELETE /api/tasks/{id}
Delete task (owner/admin only).

### GET /api/tasks/my-tasks
Tasks assigned to the current user. Filterable by `status`, paginated.

---

## Dashboard

### GET /api/dashboard

Returns aggregated statistics for the current user's accessible projects.

**Response 200**
```json
{
  "success": true,
  "data": {
    "totalProjects": 3,
    "activeProjects": 2,
    "planningProjects": 1,
    "completedProjects": 0,
    "onHoldProjects": 0,
    "totalStories": 12,
    "totalTasks": 48,
    "completedTasks": 20,
    "pendingTasks": 28,
    "inProgressTasks": 8,
    "reviewTasks": 3,
    "overdueTasks": 2,
    "taskCompletionPercent": 41.7,
    "unreadNotifications": 3,
    "myPendingTasks": [ { "id": 10, "title": "...", "status": "IN_PROGRESS", "dueDate": "2024-02-15" } ],
    "recentTasks": [ ... ],
    "projectSummaries": [
      { "projectId": 1, "projectName": "Website", "projectStatus": "ACTIVE", "totalTasks": 20, "completedTasks": 8, "completionPercent": 40.0 }
    ]
  }
}
```

---

## Notifications

### GET /api/notifications
Paginated notifications for the current user. Newest first.

**Query Params:** `page`, `size`

**Response item shape:**
```json
{
  "id": 1,
  "message": "Task \"Build login form\" is due on 2024-02-15.",
  "type": "TASK_DUE_SOON",
  "read": false,
  "status": "SENT",
  "taskId": 10,
  "taskTitle": "Build login form",
  "userId": 3,
  "createdAt": "2024-02-14T09:00:00"
}
```

### GET /api/notifications/unread-count
Returns `{ "success": true, "data": 3 }`.

### PATCH /api/notifications/{id}/read
Mark a single notification as read. Returns the updated notification.

### PATCH /api/notifications/read-all
Mark all notifications as read.

---

## Standard Error Response

All errors follow the same envelope:

```json
{
  "success": false,
  "message": "Project not found with id: '99'",
  "timestamp": "2024-02-14T10:30:00"
}
```

Validation errors include a `data` field with per-field messages:
```json
{
  "success": false,
  "message": "Validation failed",
  "data": {
    "name": "Project name is required",
    "deadline": "must be a future date"
  }
}
```

## HTTP Status Codes Used

| Code | Meaning |
|---|---|
| 200 | OK |
| 201 | Created |
| 400 | Bad Request / Validation error |
| 401 | Unauthorized (missing or invalid token) |
| 403 | Forbidden (authenticated but not permitted) |
| 404 | Not Found |
| 409 | Conflict (duplicate username/email/membership) |
| 500 | Internal Server Error |
