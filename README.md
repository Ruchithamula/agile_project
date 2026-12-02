# TeamFlow – Agile Project Management Tool

> A full-stack, production-minded Agile project management web application built with React, Spring Boot, and SQLite.

---

## Table of Contents

1. [Project Overview](#project-overview)
2. [Problem Statement](#problem-statement)
3. [Key Features](#key-features)
4. [Technology Stack](#technology-stack)
5. [Architecture Overview](#architecture-overview)
6. [Application Workflow](#application-workflow)
7. [Database Schema](#database-schema)
8. [API Documentation](#api-documentation)
9. [Setup Instructions](#setup-instructions)
10. [Environment Variables](#environment-variables)
11. [Running the Application](#running-the-application)
12. [Async Notification Workflow](#async-notification-workflow)
13. [Failure Handling & Retry Strategy](#failure-handling--retry-strategy)
14. [Security Considerations](#security-considerations)
15. [Design Decisions & Tradeoffs](#design-decisions--tradeoffs)
16. [AI Tools Disclosure](#ai-tools-disclosure)
17. [Future Improvements](#future-improvements)

---

## Project Overview

TeamFlow is an Agile project management tool for small development teams (3–10 members). It provides a complete hierarchy of **Project → User Story → Task**, a Kanban board with drag-and-drop, real-time-ish deadline notifications, a rich dashboard with charts, and full JWT-based authentication with role-based access control.

---

## Problem Statement

Small development teams often lack affordable, self-hosted tools that give them full Agile workflow support without cloud lock-in. TeamFlow solves this by providing:

- Structured project → story → task hierarchy
- Visual Kanban board for daily work tracking
- Automated deadline reminder notifications
- Role-based access so team leads control sensitive actions
- A self-contained SQLite backend that requires zero database server setup

---

## Key Features

| Feature | Details |
|---|---|
| Authentication | JWT (HS256), BCrypt-12 password hashing, first-user-is-admin |
| Projects | CRUD, member management, status tracking, deadline |
| User Stories | CRUD per project, priority & status filtering |
| Tasks | CRUD per story, assignment, due dates, status updates |
| Kanban Board | Drag-and-drop columns (Todo → In Progress → Review → Completed) |
| Dashboard | 8 stat cards, doughnut + bar charts, my pending tasks, project progress |
| Notifications | Async background generation, deduplication, PENDING/SENT/FAILED status, retry |
| API Docs | Swagger UI at `http://localhost:8080/swagger-ui/index.html` |
| Security | JWT filter, CORS config, project-level access control, input validation |

---

## Technology Stack

### Backend
| Layer | Technology |
|---|---|
| Language | Java 17 |
| Framework | Spring Boot 3.2 |
| ORM | Spring Data JPA / Hibernate |
| Security | Spring Security 6, JWT (jjwt 0.11.5) |
| Database | SQLite 3.44 via `sqlite-jdbc` |
| Dialect | `hibernate-community-dialects` SQLiteDialect |
| Async | `@Async` with custom `ThreadPoolTaskExecutor` |
| Scheduler | Spring `@Scheduled` |
| API Docs | SpringDoc OpenAPI 2.3 (Swagger UI) |
| Build | Maven 3 |

### Frontend
| Layer | Technology |
|---|---|
| Framework | React 18 |
| Routing | React Router 6 |
| HTTP Client | Axios 1.6 |
| Charts | Chart.js 4 + react-chartjs-2 |
| Drag & Drop | @hello-pangea/dnd |
| Toasts | react-hot-toast |
| Styling | Custom CSS (CSS variables, no framework) |

---

## Architecture Overview

```
┌─────────────────────────────────────────────────────────┐
│                   React Frontend :3000                   │
│  ┌─────────┐  ┌──────────┐  ┌──────────┐  ┌─────────┐  │
│  │  Pages  │  │Components│  │ API Layer│  │AuthCtx  │  │
│  │Dashboard│  │Sidebar   │  │axios.js  │  │JWT store│  │
│  │Kanban   │  │Modals    │  │*Api.js   │  │         │  │
│  │...etc   │  │Badge/etc │  │          │  │         │  │
│  └────┬────┘  └──────────┘  └────┬─────┘  └─────────┘  │
└───────┼──────────────────────────┼─────────────────────-┘
        │       REST / JSON        │  Bearer JWT
        ▼                          ▼
┌─────────────────────────────────────────────────────────┐
│               Spring Boot Backend :8080                  │
│  ┌────────────┐  ┌─────────────┐  ┌──────────────────┐  │
│  │Controllers │  │  Services   │  │  Repositories    │  │
│  │Auth        │  │AuthService  │  │UserRepository    │  │
│  │Project     │  │ProjectSvc   │  │ProjectRepository │  │
│  │Story       │  │StorySvc     │  │TaskRepository    │  │
│  │Task        │  │TaskService  │  │NotifRepository   │  │
│  │Dashboard   │  │DashboardSvc │  │...               │  │
│  │Notification│  │NotifService │  └──────────────────┘  │
│  └────────────┘  │             │           │            │
│                  │ @Async      │           ▼            │
│  ┌─────────────┐ │NotifScheduler─────► ThreadPool       │
│  │Spring Sched │ └─────────────┘      Executor          │
│  │(every 15min)│                                        │
│  └─────────────┘                                        │
│  ┌────────────┐  ┌─────────────┐  ┌──────────────────┐  │
│  │JWT Filter  │  │BCrypt       │  │GlobalExcHandler  │  │
│  │SecurityCfg │  │PasswordEnc  │  │                  │  │
│  └────────────┘  └─────────────┘  └──────────────────┘  │
└──────────────────────────────┬──────────────────────────┘
                               │  JPA/Hibernate
                               ▼
                    ┌────────────────────┐
                    │   SQLite Database  │
                    │   teamflow.db      │
                    │                   │
                    │  users            │
                    │  projects         │
                    │  project_members  │
                    │  user_stories     │
                    │  tasks            │
                    │  notifications    │
                    └────────────────────┘
```

---

## Application Workflow

1. User registers (first user → ADMIN, rest → MEMBER).
2. User logs in → receives JWT token.
3. ADMIN creates a Project, adds team members.
4. Members create User Stories within the project.
5. Stories are broken into Tasks; tasks are assigned to members.
6. Members update task status via Story Details page or Kanban Board.
7. Spring Scheduler runs every 15 minutes:
   - Finds tasks due within 24 hours → generates `TASK_DUE_SOON` notifications.
   - Finds overdue tasks → generates `TASK_OVERDUE` notifications.
   - Notifications are created asynchronously via `@Async`.
8. Users see notifications via the bell icon / Notifications page.

---

## Database Schema

See [`docs/database-schema.md`](docs/database-schema.md) for the full schema with column types and relationships.

### Entity Relationship Summary

```
users (1) ──< project_members >── (N) projects
projects (1) ──< user_stories (N)
user_stories (1) ──< tasks (N)
users (1) ──< tasks (N)   [assigned_user_id]
users (1) ──< notifications (N)
tasks (1) ──< notifications (N)
```

---

## API Documentation

The full REST API is documented via Swagger UI.

**Start the backend, then visit:** http://localhost:8080/swagger-ui/index.html

For offline reference see [`docs/api-documentation.md`](docs/api-documentation.md).

### Quick Reference

| Method | Path | Description |
|---|---|---|
| POST | /api/auth/register | Register new user |
| POST | /api/auth/login | Login, returns JWT |
| GET | /api/projects | List accessible projects |
| POST | /api/projects | Create project |
| GET | /api/projects/{id} | Get project details |
| PUT | /api/projects/{id} | Update project |
| DELETE | /api/projects/{id} | Delete project |
| POST | /api/projects/{id}/members | Add member |
| DELETE | /api/projects/{id}/members/{userId} | Remove member |
| GET | /api/projects/{pid}/stories | List stories |
| POST | /api/projects/{pid}/stories | Create story |
| GET | /api/stories/{id} | Get story |
| PUT | /api/stories/{id} | Update story |
| DELETE | /api/stories/{id} | Delete story |
| GET | /api/stories/{sid}/tasks | List tasks |
| POST | /api/stories/{sid}/tasks | Create task |
| GET | /api/tasks/{id} | Get task |
| PUT | /api/tasks/{id} | Update task |
| PATCH | /api/tasks/{id}/status | Update task status (Kanban) |
| DELETE | /api/tasks/{id} | Delete task |
| GET | /api/tasks/my-tasks | My assigned tasks |
| GET | /api/dashboard | Dashboard stats |
| GET | /api/notifications | My notifications |
| PATCH | /api/notifications/{id}/read | Mark read |
| PATCH | /api/notifications/read-all | Mark all read |
| GET | /api/users | All users |
| GET | /api/users/me | Current user profile |
| PUT | /api/users/me | Update profile |

---

## Setup Instructions

### Prerequisites

- **Java 17+** — [Download](https://adoptium.net/)
- **Maven 3.6+** — [Download](https://maven.apache.org/download.cgi)
- **Node.js 18+** — [Download](https://nodejs.org/)
- **npm 9+** (comes with Node.js)

### Backend Setup

```bash
cd teamflow-backend
mvn clean install -DskipTests
mvn spring-boot:run
```

The backend starts on **http://localhost:8080**.  
The SQLite database file `teamflow.db` is created automatically in the working directory.

### Frontend Setup

```bash
cd teamflow-frontend
npm install
npm start
```

The frontend starts on **http://localhost:3000** and proxies API calls to `localhost:8080`.

---

## Environment Variables

All variables have safe defaults for local development. Override for production:

| Variable | Default | Description |
|---|---|---|
| `JWT_SECRET` | (long default string) | HS256 signing key — **change in production** |
| `JWT_EXPIRATION_MS` | `86400000` (24h) | Token expiry in milliseconds |
| `TEAMFLOW_DB_PATH` | `./teamflow.db` | SQLite database file path |
| `CORS_ORIGINS` | `http://localhost:3000,http://localhost:5173` | Allowed CORS origins |
| `NOTIFICATION_CRON` | `0 */15 * * * *` | Scheduler cron (every 15 min) |
| `NOTIFICATION_DUE_SOON_HOURS` | `24` | Hours ahead to flag as "due soon" |
| `NOTIFICATION_MAX_RETRY` | `3` | Max retry attempts for failed notifications |

Set via environment or in `application.properties`.

### Example for Linux/Mac

```bash
export JWT_SECRET="your-very-long-secret-key-at-least-256-bits"
export TEAMFLOW_DB_PATH="/data/teamflow.db"
mvn spring-boot:run
```

### Example for Windows

```cmd
set JWT_SECRET=your-very-long-secret-key-at-least-256-bits
mvn spring-boot:run
```

---

## Running the Application

1. Start backend: `cd teamflow-backend && mvn spring-boot:run`
2. Start frontend: `cd teamflow-frontend && npm start`
3. Open **http://localhost:3000** in your browser.
4. Register the first user (automatically becomes **ADMIN**).
5. Create a project, add stories, add tasks, invite team members.
6. Open **http://localhost:8080/swagger-ui/index.html** to explore the API.

### Running Tests

```bash
cd teamflow-backend
mvn test
```

Tests use an H2 in-memory database (configured in `src/test/resources/application-test.properties`) so SQLite is not required for the test suite.

---

## Async Notification Workflow

### How It Works

```
Every 15 minutes (Spring @Scheduled)
         │
         ▼
NotificationScheduler.checkDeadlines()
   ├── TaskRepository.findTasksDueBetween(today, today+24h)
   │        └── for each task with assigned user
   │                └── NotificationService.createNotificationAsync()  ← @Async
   │                        ├── Check deduplication (userId + taskId + type)
   │                        ├── Save Notification{status=PENDING}
   │                        └── processNotification(id)
   │                                ├── Log delivery (or call real provider)
   │                                └── Set status=SENT / FAILED
   │
   └── TaskRepository.findOverdueTasks(today)
            └── same flow with type=TASK_OVERDUE
```

The `@Async` annotation causes `createNotificationAsync()` to run in the dedicated `notificationExecutor` thread pool (4–8 threads, queue capacity 100). This means the scheduler loop returns immediately without waiting for each notification to be processed.

**Deduplication:** Before creating a notification, the service checks for an existing record with the same `(userId, taskId, type)` combination. This prevents flooding users with repeated reminders on every scheduler tick.

**Thread pool configuration** (via `application.properties`):
```
spring.task.execution.pool.core-size=4
spring.task.execution.pool.max-size=8
spring.task.execution.pool.queue-capacity=100
```

---

## Failure Handling & Retry Strategy

If `processNotification()` throws (e.g., network timeout to an email provider), the notification's status is set to `FAILED` and `retryCount` is incremented, with the error message stored in `lastError`.

A separate scheduler job runs **every 30 minutes** to retry failed notifications:

```java
@Scheduled(fixedDelayString = "1800000", initialDelayString = "60000")
public void retryFailedNotifications()
```

It queries for all notifications where `status = FAILED AND retryCount < maxRetry` (default: 3). Each is reset to `PENDING` and re-processed. After 3 failures the notification stays `FAILED` and is excluded from future retries — it remains in the database for auditing.

**Logging:** Every processing attempt is logged at INFO/ERROR level with `notificationId`, `userId`, `type`, and attempt count. This creates a full audit trail in application logs.

---

## Security Considerations

| Concern | Implementation |
|---|---|
| Password storage | BCrypt with strength 12 (intentionally slow) |
| Token security | JWT HS256 with configurable secret — use 256-bit key in production |
| Token expiry | 24 hours (configurable) |
| Stateless sessions | No server-side session; `SessionCreationPolicy.STATELESS` |
| Project isolation | Every API validates user membership before returning data |
| Input validation | Bean Validation (`@NotBlank`, `@Size`, `@Email`) on all DTOs |
| CORS | Explicit allow-list via `CorsConfig` — no wildcard `*` |
| DTOs | JPA entities never serialised directly to JSON |
| SQL injection | Hibernate JPQL with parameterised queries throughout |
| Sensitive config | Secrets via environment variables, not hardcoded |

**Production checklist:**
- Replace the default `JWT_SECRET` with a securely generated 256-bit key.
- Set `CORS_ORIGINS` to your actual frontend domain.
- Use HTTPS (reverse proxy such as nginx or Caddy).
- Back up `teamflow.db` regularly.

---

## Design Decisions & Tradeoffs

| Decision | Rationale | Tradeoff |
|---|---|---|
| SQLite | Zero-config, file-based, no server required; perfect for small teams | Not suitable for concurrent write-heavy workloads >10 users; switch to PostgreSQL for scale |
| JWT (stateless) | Simple horizontal scaling; no server-side session store | Token revocation requires expiry or a blocklist; not implemented here |
| First-user ADMIN | Friction-free onboarding | Could be a security issue if someone registers before the legitimate admin — mitigated by allowing role changes |
| @Async notifications | Non-blocking scheduler; keeps response times fast | Notifications are eventually consistent, not real-time |
| Custom CSS | No framework dependency, full control over design tokens | More CSS to maintain vs Bootstrap/Tailwind |
| @hello-pangea/dnd | Maintained fork of react-beautiful-dnd, works with React 18 | Larger bundle than a minimal drag lib |
| H2 for tests | Avoids SQLite dialect issues in CI, fast in-memory setup | Minor dialect divergence possible for complex SQLite-specific queries |

---



## Future Improvements

- **Real-time updates** via WebSockets (Spring WebSocket + STOMP) for live Kanban collaboration
- **Email notifications** by integrating with SMTP/SendGrid in `NotificationService.processNotification()`
- **File attachments** on tasks (store in local FS or S3)
- **Sprint management** — wrap user stories into sprints with velocity tracking
- **Activity feed** — a full audit log of every change in the system
- **PostgreSQL support** — swap the dialect and driver for production scale
- **Docker Compose** setup — single `docker-compose up` to run both frontend and backend
- **CI/CD pipeline** — GitHub Actions for build + test on every push
- **Dark mode** — the CSS variable architecture makes this straightforward to add
- **Mobile app** — the REST API is fully decoupled and ready to serve a React Native client
