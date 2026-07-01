<div align="center">

# 📋 TaskFlow — Task Management System

**A full-stack task management application built with Spring Boot & React**

[![Java](https://img.shields.io/badge/Java-21-ED8B00?style=flat&logo=openjdk&logoColor=white)](https://openjdk.org/projects/jdk/21/)
[![Spring Boot](https://img.shields.io/badge/Spring_Boot-4.1-6DB33F?style=flat&logo=spring-boot&logoColor=white)](https://spring.io/projects/spring-boot)
[![React](https://img.shields.io/badge/React-18-61DAFB?style=flat&logo=react&logoColor=black)](https://react.dev/)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-4169E1?style=flat&logo=postgresql&logoColor=white)](https://www.postgresql.org/)
[![JWT](https://img.shields.io/badge/JWT-Auth-000000?style=flat&logo=jsonwebtokens&logoColor=white)](https://jwt.io/)
[![Vite](https://img.shields.io/badge/Vite-5-646CFF?style=flat&logo=vite&logoColor=white)](https://vitejs.dev/)

</div>

---

## 📖 Overview

**TaskFlow** is a production-ready task management REST API with a React frontend. It supports full task lifecycle management, role-based access control, real-time notifications, file attachments, threaded comments, and an admin reporting dashboard — all secured with JWT authentication.

---

## ✨ Features

### 🔐 Authentication & Security
- JWT-based stateless authentication (JJWT 0.13.0)
- BCrypt password hashing
- Role-based access control: `USER` and `ADMIN`
- Axios request interceptors — auto-attach token on every call
- Auto-logout on `401 Unauthorized`

### 📝 Task Management
| Feature | Details |
|---------|---------|
| Full CRUD | Create, read, update, delete tasks |
| Lifecycle | `OPEN → IN_PROGRESS → COMPLETED → CLOSED` |
| Assignment | Assign tasks to any user |
| Priority | `LOW`, `MEDIUM`, `HIGH`, `URGENT` |
| Due Dates | Overdue tracking in admin reports |
| History | Complete audit trail on every action |

### 💬 Comments
- Add, edit, and delete comments per task
- Only comment author or ADMIN can edit/delete
- Notifications fired on new comments

### 📎 Attachments
- Upload files up to 10 MB per task
- Stored on server filesystem (local `uploads/` folder)
- Download with original filename
- Server file paths **never** exposed in API responses

### 🔔 Notifications
- In-app notifications for:
  - Task assigned to you
  - Status changed on your task
  - Task closed / reopened
  - New comment on your task
  - File uploaded to your task
- Mark single or all as read
- Duplicate-safe (same user + message + task = one notification)

### 🛡️ Admin Panel
- View all registered users
- Task summary report (total / open / in-progress / completed / closed / **overdue**)
- User performance report (assigned / completed / open per user)
- All data returned without passwords

---

## 🏗️ Tech Stack

| Layer | Technology |
|-------|-----------|
| Language | Java 21 |
| Framework | Spring Boot 4.1 |
| Security | Spring Security 6 + JJWT 0.13.0 |
| Database | PostgreSQL |
| ORM | Spring Data JPA / Hibernate |
| Validation | Jakarta Bean Validation |
| Frontend | React 18 + Vite 5 |
| Routing | React Router DOM v7 |
| HTTP Client | Axios |
| Styling | Plain CSS (no frameworks) |
| Build Tools | Maven Wrapper, Vite |

---

## 📁 Project Structure

```
taskmanagement project/
├── taskmanagement/              # Spring Boot backend
│   ├── src/main/java/com/janani/taskmanagement/
│   │   ├── config/              # SecurityConfig, CorsConfig, AdminBootstrap
│   │   ├── controller/          # REST controllers (Auth, Task, Comment, ...)
│   │   ├── dto/                 # Request/Response DTOs (no passwords exposed)
│   │   ├── entity/              # JPA entities
│   │   ├── exception/           # Global exception handler
│   │   ├── repository/          # Spring Data JPA repositories
│   │   ├── security/            # JwtService, JwtAuthFilter, CustomUserDetailsService
│   │   └── service/             # Business logic
│   └── src/main/resources/
│       └── application.properties
├── frontend/                    # React + Vite frontend
│   ├── src/
│   │   ├── api/                 # Axios client + API functions + auth utils
│   │   ├── components/          # Sidebar, ProtectedRoute, AdminRoute, Badges
│   │   └── pages/               # Login, Register, Dashboard, MyTasks, etc.
│   └── .env.example
└── README.md
```

---

## 🚀 Getting Started

### Prerequisites

- Java 21+
- Maven (or use included `mvnw`)
- Node.js 18+
- PostgreSQL 14+

---

### 1️⃣ PostgreSQL Setup

```sql
-- Run in psql or pgAdmin
CREATE DATABASE task_management_db;
```

Ensure PostgreSQL is running on `localhost:5432` with user `postgres`.

---

### 2️⃣ Backend Setup

**Clone and navigate to backend:**
```bash
cd taskmanagement
```

**Configure** `src/main/resources/application.properties`:
```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/task_management_db
spring.datasource.username=postgres
spring.datasource.password=your_password_here

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true

server.port=8080

jwt.secret=taskmanagementprojectsecretkeymustbeatleast32characterslong
jwt.expiration=86400000

spring.servlet.multipart.max-file-size=10MB
spring.servlet.multipart.max-request-size=10MB
app.upload.dir=uploads

app.cors.allowed-origin=http://localhost:5173
```

**Run the backend:**
```powershell
.\mvnw.cmd spring-boot:run
```

The API starts at **http://localhost:8080**.

> **On first startup**, an admin account is automatically created:
> | Field | Value |
> |-------|-------|
> | Email | `admin@taskmanager.local` |
> | Password | `Admin@123` |
> | Role | `ADMIN` |

---

### 3️⃣ Frontend Setup

**Navigate to frontend:**
```bash
cd frontend
```

**Create** `.env` from the example:
```bash
cp .env.example .env
```

`.env` contents:
```env
VITE_API_BASE_URL=http://localhost:8080
```

**Install dependencies and run:**
```bash
npm install
npm run dev
```

Frontend runs at **http://localhost:5173**.

---

## 🗺️ Frontend Pages

| Route | Page | Access |
|-------|------|--------|
| `/login` | Login | Public |
| `/register` | Register | Public |
| `/dashboard` | Dashboard (summary + notifications) | Authenticated |
| `/tasks` | My Tasks (search + filter) | Authenticated |
| `/tasks/new` | Create Task | Authenticated |
| `/tasks/:id` | Task Details + Comments + Attachments | Authenticated |
| `/tasks/:id/edit` | Edit Task | Creator / ADMIN |
| `/notifications` | Notifications | Authenticated |
| `/admin` | Admin Dashboard | **ADMIN only** |

---

## 📡 API Reference

### Authentication
| Method | Endpoint | Description | Auth |
|--------|----------|-------------|------|
| POST | `/api/auth/register` | Register new user | Public |
| POST | `/api/auth/login` | Login → returns JWT | Public |
| GET | `/api/health` | Health check | Public |
| GET | `/api/me` | Get current user info | 🔒 |

### Tasks
| Method | Endpoint | Description | Auth |
|--------|----------|-------------|------|
| POST | `/api/tasks` | Create task | 🔒 |
| GET | `/api/tasks` | List accessible tasks | 🔒 |
| GET | `/api/tasks/{id}` | Get task by ID | 🔒 |
| PUT | `/api/tasks/{id}` | Update task | 🔒 Creator/ADMIN |
| DELETE | `/api/tasks/{id}` | Delete task | 🔒 Creator/ADMIN |
| PUT | `/api/tasks/{id}/assign/{userId}` | Assign to user | 🔒 Creator/ADMIN |
| PUT | `/api/tasks/{id}/status` | Change status | 🔒 |
| PUT | `/api/tasks/{id}/close` | Close task | 🔒 Creator/ADMIN |
| PUT | `/api/tasks/{id}/reopen` | Reopen task | 🔒 Creator/ADMIN |
| GET | `/api/tasks/{id}/history` | Audit history | 🔒 |

### Comments
| Method | Endpoint | Description | Auth |
|--------|----------|-------------|------|
| POST | `/api/tasks/{taskId}/comments` | Add comment | 🔒 |
| GET | `/api/tasks/{taskId}/comments` | List comments | 🔒 |
| PUT | `/api/tasks/{taskId}/comments/{id}` | Edit comment | 🔒 Author/ADMIN |
| DELETE | `/api/tasks/{taskId}/comments/{id}` | Delete comment | 🔒 Author/ADMIN |

### Attachments
| Method | Endpoint | Description | Auth |
|--------|----------|-------------|------|
| POST | `/api/tasks/{taskId}/attachments` | Upload file (multipart) | 🔒 |
| GET | `/api/tasks/{taskId}/attachments` | List attachments | 🔒 |
| GET | `/api/attachments/{id}/download` | Download file | 🔒 |
| DELETE | `/api/attachments/{id}` | Delete attachment | 🔒 Uploader/Creator/ADMIN |

### Notifications
| Method | Endpoint | Description | Auth |
|--------|----------|-------------|------|
| GET | `/api/notifications` | List notifications (newest first) | 🔒 |
| PUT | `/api/notifications/{id}/read` | Mark one as read | 🔒 |
| PUT | `/api/notifications/read-all` | Mark all as read | 🔒 |

### Admin (ADMIN role required)
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/admin/users` | List all users |
| GET | `/api/admin/reports/task-summary` | Task count breakdown |
| GET | `/api/admin/reports/user-performance` | Per-user task stats |

---

## 🔑 Authorization Rules

| Action | Who Can Do It |
|--------|--------------|
| View task | Creator, Assignee, ADMIN |
| Edit / Delete task | Creator, ADMIN |
| Assign task | Creator, ADMIN |
| Change status → IN_PROGRESS / COMPLETED | Assignee, Creator, ADMIN |
| Close task | Creator, ADMIN |
| Reopen task | Creator, ADMIN |
| Edit / Delete comment | Comment Author, ADMIN |
| Delete attachment | Uploader, Creator, ADMIN |
| Admin endpoints | ADMIN only |

---

## 🧪 Quick API Test (PowerShell)

```powershell
# Login as admin
$r = Invoke-RestMethod -Uri http://localhost:8080/api/auth/login `
     -Method POST -ContentType "application/json" `
     -Body '{"email":"admin@taskmanager.local","password":"Admin@123"}'
$tok = $r.token

# Create a task
$task = Invoke-RestMethod -Uri http://localhost:8080/api/tasks `
        -Method POST -ContentType "application/json" `
        -Headers @{ Authorization = "Bearer $tok" } `
        -Body '{"title":"Fix login bug","priority":"HIGH","description":"Investigate JWT expiry"}'
$tid = $task.id

# Register + login a user, assign them
Invoke-RestMethod -Uri http://localhost:8080/api/auth/register `
  -Method POST -ContentType "application/json" `
  -Body '{"name":"Alice","email":"alice@test.com","password":"Alice@123"}'
$ar  = Invoke-RestMethod -Uri http://localhost:8080/api/auth/login `
       -Method POST -ContentType "application/json" `
       -Body '{"email":"alice@test.com","password":"Alice@123"}'
$atok = $ar.token
$aid  = (Invoke-RestMethod -Uri http://localhost:8080/api/me -Headers @{Authorization="Bearer $atok"}).id

Invoke-RestMethod -Uri "http://localhost:8080/api/tasks/$tid/assign/$aid" `
  -Method PUT -Headers @{ Authorization = "Bearer $tok" }

# Alice marks IN_PROGRESS → admin closes → check notifications
Invoke-RestMethod -Uri "http://localhost:8080/api/tasks/$tid/status" `
  -Method PUT -ContentType "application/json" `
  -Headers @{Authorization="Bearer $atok"} -Body '{"status":"IN_PROGRESS"}'
Invoke-RestMethod -Uri "http://localhost:8080/api/tasks/$tid/close" `
  -Method PUT -Headers @{Authorization="Bearer $tok"}
Invoke-RestMethod -Uri http://localhost:8080/api/notifications `
  -Headers @{Authorization="Bearer $atok"}

# Admin reports
Invoke-RestMethod -Uri http://localhost:8080/api/admin/reports/task-summary `
  -Headers @{Authorization="Bearer $tok"}
Invoke-RestMethod -Uri http://localhost:8080/api/admin/reports/user-performance `
  -Headers @{Authorization="Bearer $tok"}
```

---

## 📸 Screenshots

> _Screenshots can be added here after running the application._

---

## 📦 Build for Production

**Backend:**
```powershell
cd taskmanagement
.\mvnw.cmd clean package -DskipTests
java -jar target/taskmanagement-0.0.1-SNAPSHOT.jar
```

**Frontend:**
```bash
cd frontend
npm run build
# Output in frontend/dist/
```

---

## 🤝 Contributing

1. Fork the repo
2. Create a feature branch: `git checkout -b feature/my-feature`
3. Commit changes: `git commit -m "Add my feature"`
4. Push: `git push origin feature/my-feature`
5. Open a Pull Request

---

## 📄 License

This project is open source and available under the [MIT License](LICENSE).

---

<div align="center">
Made with ☕ by <a href="https://github.com/jananikuppan04-sys">Janani Kuppan</a>
</div>
