# Contributing

## Branch naming

- `feature/<short-description>`
- `fix/<short-description>`
- `chore/<short-description>`

## Commit messages

Use Conventional Commits:

- `feat(students): add student profile`
- `fix(auth): reject disabled accounts`
- `chore(ci): add dependency caching`

## Validation

```bash
cd backend
./mvnw test

cd ../frontend
npm ci
npm run build

cd ..
docker compose --env-file .env -f deployment/docker-compose.yml config
```

Do not commit `.env`, database files, build output, dependencies or generated artifacts.
