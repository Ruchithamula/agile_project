# TeamFlow – Database Schema

## Overview

TeamFlow uses SQLite managed by Hibernate ORM. The schema is auto-created by `spring.jpa.hibernate.ddl-auto=update` on first run.

---

## Entity Relationship Diagram

```
┌──────────────────┐       ┌─────────────────────┐
│      users       │       │      projects        │
│──────────────────│       │─────────────────────-│
│ id (PK)          │◄──────│ owner_id (FK)        │
│ username (UNIQUE)│       │ id (PK)              │
│ email (UNIQUE)   │       │ name                 │
│ password         │       │ description          │
│ full_name        │       │ status               │
│ role             │       │ start_date           │
│ bio              │       │ deadline             │
│ avatar_url       │       │ created_at           │
│ is_active        │       │ updated_at           │
│ created_at       │       └──────────┬───────────┘
│ updated_at       │                  │ 1
└────────┬─────────┘                  │
         │ 1                          │ N
         │                  ┌─────────▼──────────┐
         │                  │   user_stories      │
         │       ┌──────────│─────────────────────│
         │       │          │ id (PK)             │
         │       │          │ project_id (FK)     │
         │       │          │ title               │
         │       │          │ description         │
         │       │          │ priority            │
         │       │          │ status              │
         │       │          │ created_at          │
         │       │          │ updated_at          │
         │       │          └──────────┬──────────┘
         │       │                     │ 1
         │       │                     │ N
         │       │          ┌──────────▼──────────┐
         │  1    │          │        tasks         │
         ├───────┼──────────│──────────────────────│
         │       │          │ id (PK)              │
         │       │          │ story_id (FK)        │
         │       │          │ assigned_user_id (FK)│
         │       │          │ title                │
         │       │          │ description          │
         │       │          │ priority             │
         │       │          │ status               │
         │       │          │ due_date             │
         │       │          │ created_at           │
         │       │          │ updated_at           │
         │       │          └──────────┬───────────┘
         │       │                     │ 1
         │       │                     │ N
         │       │          ┌──────────▼───────────┐
         │  1    │          │     notifications     │
         └───────┼──────────│───────────────────────│
                 │          │ id (PK)               │
                 │          │ user_id (FK)          │
                 │          │ task_id (FK)          │
                 │          │ type                  │
                 │          │ message               │
                 │          │ is_read               │
                 │          │ status                │
                 │          │ retry_count           │
                 │          │ last_error            │
                 │          │ processed_at          │
                 │          │ created_at            │
                 │          │ updated_at            │
                 │          └───────────────────────┘
                 │
                 │ N
     ┌───────────▼──────────────┐
     │      project_members     │
     │──────────────────────────│
     │ id (PK)                  │
     │ project_id (FK)          │
     │ user_id (FK)             │
     │ project_role             │
     │ joined_at                │
     │ UNIQUE(project_id,user_id)│
     └──────────────────────────┘
```

---

## Table Definitions

### users

| Column | Type | Constraints |
|---|---|---|
| id | INTEGER | PK, AUTO_INCREMENT |
| username | VARCHAR(50) | NOT NULL, UNIQUE |
| email | VARCHAR(100) | NOT NULL, UNIQUE |
| password | VARCHAR | NOT NULL (BCrypt hash) |
| full_name | VARCHAR(100) | |
| role | VARCHAR(20) | NOT NULL, DEFAULT 'MEMBER' |
| bio | VARCHAR(500) | |
| avatar_url | VARCHAR(500) | |
| is_active | BOOLEAN | NOT NULL, DEFAULT true |
| created_at | DATETIME | NOT NULL |
| updated_at | DATETIME | |

**Indexes:** `idx_users_email` (unique), `idx_users_username` (unique)

---

### projects

| Column | Type | Constraints |
|---|---|---|
| id | INTEGER | PK, AUTO_INCREMENT |
| name | VARCHAR(150) | NOT NULL |
| description | VARCHAR(2000) | |
| status | VARCHAR(20) | NOT NULL, DEFAULT 'PLANNING' |
| start_date | DATE | |
| deadline | DATE | |
| owner_id | INTEGER | FK → users.id, NOT NULL |
| created_at | DATETIME | NOT NULL |
| updated_at | DATETIME | |

**Indexes:** `idx_projects_owner`, `idx_projects_status`  
**Cascade:** DELETE cascades to `project_members` and `user_stories`

---

### project_members

| Column | Type | Constraints |
|---|---|---|
| id | INTEGER | PK, AUTO_INCREMENT |
| project_id | INTEGER | FK → projects.id, NOT NULL |
| user_id | INTEGER | FK → users.id, NOT NULL |
| project_role | VARCHAR(20) | NOT NULL, DEFAULT 'MEMBER' |
| joined_at | DATETIME | NOT NULL |

**Constraints:** `UNIQUE(project_id, user_id)`  
**Indexes:** `idx_pm_project`, `idx_pm_user`

---

### user_stories

| Column | Type | Constraints |
|---|---|---|
| id | INTEGER | PK, AUTO_INCREMENT |
| title | VARCHAR(200) | NOT NULL |
| description | VARCHAR(2000) | |
| priority | VARCHAR(20) | NOT NULL, DEFAULT 'MEDIUM' |
| status | VARCHAR(20) | NOT NULL, DEFAULT 'BACKLOG' |
| project_id | INTEGER | FK → projects.id, NOT NULL |
| created_at | DATETIME | NOT NULL |
| updated_at | DATETIME | |

**Indexes:** `idx_stories_project`, `idx_stories_status`, `idx_stories_priority`  
**Cascade:** DELETE cascades to `tasks`

---

### tasks

| Column | Type | Constraints |
|---|---|---|
| id | INTEGER | PK, AUTO_INCREMENT |
| title | VARCHAR(200) | NOT NULL |
| description | VARCHAR(2000) | |
| priority | VARCHAR(20) | NOT NULL, DEFAULT 'MEDIUM' |
| status | VARCHAR(20) | NOT NULL, DEFAULT 'TODO' |
| due_date | DATE | |
| story_id | INTEGER | FK → user_stories.id, NOT NULL |
| assigned_user_id | INTEGER | FK → users.id, NULLABLE |
| created_at | DATETIME | NOT NULL |
| updated_at | DATETIME | |

**Indexes:** `idx_tasks_story`, `idx_tasks_assigned_user`, `idx_tasks_status`, `idx_tasks_priority`, `idx_tasks_due_date`

---

### notifications

| Column | Type | Constraints |
|---|---|---|
| id | INTEGER | PK, AUTO_INCREMENT |
| user_id | INTEGER | FK → users.id, NOT NULL |
| task_id | INTEGER | FK → tasks.id, NULLABLE |
| type | VARCHAR(30) | NOT NULL |
| message | VARCHAR(500) | NOT NULL |
| is_read | BOOLEAN | NOT NULL, DEFAULT false |
| status | VARCHAR(10) | NOT NULL, DEFAULT 'PENDING' |
| retry_count | INTEGER | NOT NULL, DEFAULT 0 |
| last_error | VARCHAR(1000) | |
| processed_at | DATETIME | |
| created_at | DATETIME | NOT NULL |
| updated_at | DATETIME | |

**Indexes:** `idx_notif_user`, `idx_notif_task`, `idx_notif_status`, `idx_notif_read`, `idx_notif_task_type`  
**Deduplication:** Composite check on `(user_id, task_id, type)` in `NotificationRepository.existsByUserIdAndTaskIdAndType()`

---

## Enum Values

| Enum | Values |
|---|---|
| Role | ADMIN, MEMBER |
| ProjectStatus | PLANNING, ACTIVE, COMPLETED, ON_HOLD |
| StoryStatus | BACKLOG, TODO, IN_PROGRESS, DONE |
| TaskStatus | TODO, IN_PROGRESS, REVIEW, COMPLETED |
| Priority | LOW, MEDIUM, HIGH, CRITICAL |
| NotificationType | TASK_DUE_SOON, TASK_OVERDUE, TASK_ASSIGNED, PROJECT_ADDED, STORY_UPDATED, TASK_STATUS_CHANGED |
| NotificationStatus | PENDING, SENT, FAILED |
