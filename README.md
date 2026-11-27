# User Management System (Backend API)

A Java Spring Boot REST API for managing users, roles, and authentication.

The application includes JWT-based authentication, role-based access control, user management operations, and automated testing.
It also incorporates tools and practices such as Docker, GitHub Actions, and code quality analysis as part of the development process.

---

## Engineering Highlights

### Security & Authentication
- JWT authentication using access and refresh tokens
- HTTP-only cookies for refresh token handling
- Role-Based Access Control (ADMIN / USER)

### Backend Architecture
- Layered architecture (Controller → Service → Repository)
- Stateless REST API design using Spring Security
- Global exception handling with @ControllerAdvice

### Application Initialization & Administration
- Application startup initialization for required roles and admin user
- Admin-controlled endpoint for resetting demo application data

### Testing & Quality
- Unit tests (H2) + integration tests (PostgreSQL)
- GitHub Actions CI pipeline runs tests and Checkstyle on pushes and pull requests targeting main
- SonarCloud static code analysis
- JaCoCo code coverage reporting
- Automated test result and coverage report generation, with reports uploaded as GitHub Actions artifacts

### DevOps
- Docker and Docker Compose for local development
- Backend deployment using Google Cloud Run
- Previous deployment experience with AWS EC2

---

## Architecture Documentation

For a detailed explanation of the system's architecture, authentication and authorization flows, database design, and technology decisions, see the [System Architecture](./docs/deployment/architecture.md) documentation.

---

## Live Deployment

### Live Demo

[Launch User Management System](https://user-management-frontend-ashy-two.vercel.app/)

The frontend is deployed on Vercel and communicates with
the backend API deployed on Google Cloud Run.

The backend uses a PostgreSQL database hosted by Neon.

Note: Authentication required for most endpoints.

### Demo Credentials

**Admin Access**

- Username: admin
- Password: admin123

**User Access**

- Username: user
- Password: user123

---

## Tech Stack

### Backend
- Java 21
- Spring Boot
- Spring Security (OAuth2 Resource Server)
- Spring Data JPA
- Gradle

### Authentication & Security
- JWT authentication (RSA-signed access tokens)
- BCrypt password hashing
- HTTP-only refresh token cookies
- Role-Based Access Control (RBAC)

### Database & Testing
- PostgreSQL (production + integration tests)
- H2 (unit tests)
- JUnit and Mockito
- JaCoCo (code coverage)

### DevOps & Code Quality
- Docker & Docker Compose
- GitHub Actions CI
- SonarCloud
- Checkstyle

### Deployment
- Google Cloud Run (backend)
- Neon (PostgreSQL database)
- Vercel (frontend)

---

## Key System Behaviors

### Authentication Flow
- Users authenticate via `/auth/login`
- Server issues:
    - JWT access token (Authorization header)
    - Refresh token (HTTP-only cookie)
- Access token is used for API authorization
- Refresh token silently renews sessions via `/auth/refresh-token`
- Logout invalidates refresh token

### Security Model
- Stateless authentication (no server session storage)
- Role-based access control distinguishes between ADMIN and USER roles
- Endpoint access is controlled through URL-based authorization rules configured with Spring Security request matchers

### System Management
- Application bootstraps required roles and admin user on startup
- Admin-only endpoint allows full demo reset of system state

---

## API Overview

### Authentication
```
POST /auth/login          (Public)
POST /auth/refresh-token  (Public)
GET  /auth/me             (Authenticated)
POST /auth/logout         (Public)
```

### Users
```
GET    /users          (ADMIN, USER)
GET    /users/{id}     (ADMIN only)
POST   /users          (ADMIN only)
PUT    /users/{id}     (ADMIN only)
DELETE /users/{id}     (ADMIN only)
```

### Invitations
```
POST /invitations          (ADMIN only)
GET  /invitations/validate (Public)
```

---

## Getting Started

### Prerequisites

- Git
- Docker and Docker Compose

### Local Development Setup

```bash
git clone https://github.com/ajmiller611/user-management-system-backend.git
cd user-management-system-backend
cp .env.example .env
docker compose up --build
```

Backend will run at:
```
http://localhost:8080 (or value defined by SERVER_PORT in .env)
```

---

### Stop the Application

```bash
docker compose down
```

To reset everything (including database volume):

```bash
docker compose down -v
```

---

## Related Projects

- Frontend: https://github.com/ajmiller611/user-management-system-frontend

---

## Contact

Andrew J. Miller

- GitHub: https://github.com/ajmiller611
- LinkedIn: https://linkedin.com/in/ajmiller611
- Email: ajmiller611@live.com