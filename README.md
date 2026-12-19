# UniManage

![CI](https://github.com/omkar-gorle/Smart-Student-Management/actions/workflows/ci.yml/badge.svg?branch=fix%2Fsecurity-audit)

UniManage is a full-stack student and academic management application for institutions that need secure role-based access to students, teachers, departments, courses, enrollment, attendance, examinations, results, announcements and academic analytics.

## Features

- JWT authentication with BCrypt passwords and role-based authorization
- Separate administrator, teacher and student workflows
- Student, teacher, department and course management
- Course assignments and student enrollment
- Attendance capture and academic history
- Examination and result publication
- Configurable grade points with credit-weighted GPA/CGPA support
- Announcements and notifications
- Administrative dashboard data from the database
- Docker deployment with PostgreSQL persistence

## Tech stack

- React, Vite, TypeScript, React Router, Axios, Lucide React
- Java 21, Spring Boot 4, Spring Security, Spring Data JPA, Flyway
- PostgreSQL 16
- Maven, JUnit 5
- Docker, Docker Compose, Nginx
- GitHub Actions, Dependabot, CodeQL

## Architecture

The backend uses controller, service, repository, entity, DTO, security and exception-handling layers. Controllers expose versioned `/api/v1` DTO contracts and never return JPA entities. PostgreSQL is the persistent database; Flyway migrations own the schema.

The frontend uses centralized Axios configuration, protected routing and role-aware navigation.

## Windows setup (PowerShell)

```powershell
cd backend
$env:SPRING_PROFILES_ACTIVE="dev"
$env:JWT_SECRET="DevelopmentOnlySecretKeyThatIsAtLeast32CharactersLong"
.\mvnw.cmd spring-boot:run
```

In a second terminal:

```powershell
cd frontend
npm ci
npm run dev
```

Open `http://localhost:5173`.

## macOS/Linux setup (bash)

```bash
cd backend
SPRING_PROFILES_ACTIVE=dev JWT_SECRET="DevelopmentOnlySecretKeyThatIsAtLeast32CharactersLong" ./mvnw spring-boot:run
```

In another terminal:

```bash
cd frontend
npm ci
npm run dev
```

Open `http://localhost:5173`.

## Docker

Create a local `.env` in the repository root:

```dotenv
POSTGRES_PASSWORD=replace-with-a-random-database-password
JWT_SECRET=replace-with-a-random-secret-of-at-least-32-characters
CORS_ALLOWED_ORIGIN=http://localhost
```

PowerShell secret generation:

```powershell
[Convert]::ToBase64String([Security.Cryptography.RandomNumberGenerator]::GetBytes(48))
```

bash secret generation:

```bash
openssl rand -base64 48
```

Start the application:

```bash
docker compose --env-file .env -f deployment/docker-compose.yml up --build
```

Open `http://localhost:5173`. The frontend proxies API requests to the backend at `/api/v1`.

## Tests

```bash
cd backend
./mvnw test

cd ../frontend
npm ci
npm run build
```

Validate Compose:

```bash
docker compose --env-file .env -f deployment/docker-compose.yml config
```

## Demo credentials

Development-only seed accounts are enabled only with the `dev` profile:

- `admin` / `AdminPass123!`
- `teacher` / `TeacherPass123!`
- `student` / `StudentPass123!`

**Demo credentials must be changed before production.** Production must provision users through a secure bootstrap process and must never use development seeding.

## Security

- Never commit `.env` or real credentials.
- Production requires `JWT_SECRET` and PostgreSQL variables.
- JWT secrets must be at least 32 characters.
- H2 is test/development-only and the production profile disables it.
- CORS is restricted by `CORS_ALLOWED_ORIGIN`.

## HTTPS

For local development, Docker Compose uses HTTP on the private development network. In production, terminate TLS at a managed load balancer or HTTPS reverse proxy, redirect HTTP to HTTPS, and set `CORS_ALLOWED_ORIGIN` to the public HTTPS frontend origin. Do not expose the backend container port directly.
