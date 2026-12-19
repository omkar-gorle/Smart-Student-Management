# UniManage

UniManage is a full-stack student management application with a modern role-aware interface and database-backed REST APIs.

## Implemented

- JWT authentication and persistent BCrypt user accounts
- Administrator, teacher, and student role authorization
- Student and course management
- Complete teacher management
- Teacher account linking and deactivation
- Teacher course assignment and removal
- PostgreSQL with Flyway migrations
- Docker Compose deployment
- GitHub Actions CI

## Local development

Backend:

```powershell
cd backend
$env:JWT_SECRET="<generate-a-32-byte-or-longer-secret>"
.\mvnw.cmd spring-boot:run
```

Frontend:

```powershell
cd frontend
npm install
npm run dev
```

Open `http://localhost:5173`.

## Docker

Create values for PostgreSQL and JWT secrets, then run:

```powershell
$env:POSTGRES_PASSWORD="<strong-database-password>"
$env:JWT_SECRET="<generate-a-32-byte-or-longer-secret>"
docker compose -f deployment/docker-compose.yml up --build
```

Generate a JWT secret:

```powershell
[Convert]::ToBase64String([Security.Cryptography.RandomNumberGenerator]::GetBytes(48))
```

## Testing

```powershell
cd backend
.\mvnw.cmd test

cd ../frontend
npm run build
```

## Security

- Do not commit real secrets.
- Production requires PostgreSQL environment variables.
- Development demo seeding is profile-specific.
- H2 is not exposed by production configuration.

## Project structure

- `backend/` — Spring Boot REST API and database migrations
- `frontend/` — browser application
- `deployment/` — Docker Compose deployment configuration
- `.github/workflows/` — continuous integration workflow
