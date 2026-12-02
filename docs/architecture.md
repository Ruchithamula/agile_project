# TeamFlow – Architecture Document

## System Architecture

TeamFlow follows a classic three-tier architecture:

```
┌───────────────────────────────────────────────────────────────┐
│                    Presentation Tier                           │
│                  React SPA (port 3000)                        │
│                                                               │
│  Pages          Components         State / Data               │
│  ─────────────  ─────────────────  ──────────────────────     │
│  Login          AppShell           AuthContext (JWT)          │
│  Register       Sidebar            API modules (*Api.js)       │
│  Dashboard      Topbar             react-hot-toast            │
│  Projects       Modal              Chart.js (dashboard)       │
│  Kanban         Badge / Avatar     @hello-pangea/dnd          │
│  My Tasks       EmptyState                                     │
│  Notifications  Pagination                                     │
│  Profile                                                      │
└──────────────────────┬────────────────────────────────────────┘
                       │  HTTP/JSON  (Bearer JWT)
                       │  Axios + proxy → :8080
                       ▼
┌───────────────────────────────────────────────────────────────┐
│                    Application Tier                            │
│               Spring Boot 3.2 (port 8080)                     │
│                                                               │
│  Security Layer                                               │
│  ─────────────────────────────────────────────────────────    │
│  JwtAuthenticationFilter → CustomUserDetailsService           │
│  SecurityConfig (stateless, CORS, method security)            │
│                                                               │
│  Controller Layer (REST)                                      │
│  ─────────────────────────────────────────────────────────    │
│  AuthController    /api/auth/**                               │
│  UserController    /api/users/**                              │
│  ProjectController /api/projects/**                           │
│  StoryController   /api/projects/{id}/stories, /api/stories   │
│  TaskController    /api/stories/{id}/tasks, /api/tasks        │
│  DashboardController /api/dashboard                           │
│  NotificationController /api/notifications                    │
│                                                               │
│  Service Layer                                                │
│  ─────────────────────────────────────────────────────────    │
│  AuthService       ProjectService    UserStoryService         │
│  TaskService       DashboardService  NotificationService      │
│  UserService                                                  │
│                                                               │
│  Async Layer                                                  │
│  ─────────────────────────────────────────────────────────    │
│  NotificationScheduler (@Scheduled every 15 min)              │
│  NotificationService.createNotificationAsync (@Async)         │
│  ThreadPoolTaskExecutor (4-8 threads, queue=100)              │
│                                                               │
│  Cross-Cutting                                                │
│  ─────────────────────────────────────────────────────────    │
│  GlobalExceptionHandler (@RestControllerAdvice)               │
│  OpenApiConfig (Swagger UI)                                   │
│  CorsConfig                                                   │
└──────────────────────┬────────────────────────────────────────┘
                       │  JDBC (Hibernate ORM)
                       ▼
┌───────────────────────────────────────────────────────────────┐
│                      Data Tier                                 │
│                   SQLite (teamflow.db)                        │
│                                                               │
│  Tables: users, projects, project_members,                    │
│          user_stories, tasks, notifications                   │
└───────────────────────────────────────────────────────────────┘
```

## Package Structure

```
com.teamflow
├── TeamFlowApplication.java          @SpringBootApplication
├── async/
│   └── NotificationScheduler.java    @Scheduled deadline checker
├── config/
│   ├── AsyncConfig.java              ThreadPoolTaskExecutor
│   ├── CorsConfig.java               CORS allow-list
│   ├── OpenApiConfig.java            Swagger / SpringDoc
│   └── SecurityConfig.java           Spring Security filter chain
├── controller/
│   ├── AuthController.java
│   ├── DashboardController.java
│   ├── NotificationController.java
│   ├── ProjectController.java
│   ├── TaskController.java
│   ├── UserController.java
│   └── UserStoryController.java
├── dto/
│   ├── request/                      Incoming payload validation
│   └── response/                     Outgoing DTO mapping
├── entity/                           JPA entities
├── enums/                            Status / priority / type enums
├── exception/                        Custom exceptions + handler
├── repository/                       Spring Data JPA interfaces
├── security/                         JWT provider, filter, principal
└── service/                          Business logic layer
```

## Request Flow

```
HTTP Request
    │
    ▼
JwtAuthenticationFilter
    │── valid token → set SecurityContext
    │── no token    → pass through (public endpoints)
    ▼
DispatcherServlet
    ▼
@RestController method
    │── @PreAuthorize checks (method security)
    │── @Valid triggers Bean Validation
    ▼
Service layer
    │── business logic + authorization checks
    │── JPA repository calls
    ▼
Repository (Spring Data JPA)
    ▼
Hibernate → SQLite JDBC
    ▼
Response: ApiResponse<T> wrapper { success, message, data, timestamp }
```

## Async Notification Flow

```
@Scheduled (cron every 15 min)
    │
    ▼
NotificationScheduler.checkDeadlines()
    │── findTasksDueBetween(today, today+24h)
    │── findOverdueTasks(today)
    │
    ▼  (for each task with assignedUser)
NotificationService.createNotificationAsync()   ← runs on notificationExecutor thread pool
    │── existsByUserIdAndTaskIdAndType()         ← deduplication check
    │── save Notification {PENDING}
    │── processNotification(id)
    │       ├── mark SENT (+ log)
    │       └── on exception: mark FAILED, store error, increment retryCount
    │
    ▼  (every 30 min)
retryFailedNotifications()
    │── findFailedNotificationsForRetry(maxRetry=3)
    └── reset to PENDING → processNotification() again
```

## Security Architecture

```
Request ──► JwtAuthenticationFilter
              │
              ├── extract Bearer token from Authorization header
              ├── JwtTokenProvider.validateToken()
              │       ├── signature check
              │       ├── expiry check
              │       └── malformed check
              ├── CustomUserDetailsService.loadUserByUsername()
              └── UsernamePasswordAuthenticationToken → SecurityContext
                        │
                        ▼
                  @PreAuthorize / hasRole checks
                        │
                        ▼
                  Service-layer access checks
                  (isUserProjectMember(), isOwner(), isAdmin())
```
