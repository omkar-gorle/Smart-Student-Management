# Contributing

## Setup

1. Copy `.env.example` to `.env` and replace placeholder secrets.
2. Install Java 21 and Node.js 22.
3. Start the PostgreSQL database or use Docker Compose.
4. Run the backend and frontend with the commands in `README.md`.

## Validation

- Backend: `cd backend && ./mvnw test`
- Frontend: `cd frontend && npm run build`
- Docker: `docker compose -f deployment/docker-compose.yml up --build`

Do not commit database files, build output, dependencies, `.env` files, or real credentials.
