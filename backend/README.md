# UniManage backend

The Spring Boot backend provides REST APIs for authentication and academic administration.

## Run locally

```bash
cd backend
SPRING_PROFILES_ACTIVE=dev JWT_SECRET="DevelopmentOnlySecretKeyThatIsAtLeast32CharactersLong" ./mvnw spring-boot:run
```

PowerShell:

```powershell
$env:SPRING_PROFILES_ACTIVE="dev"
$env:JWT_SECRET="DevelopmentOnlySecretKeyThatIsAtLeast32CharactersLong"
.\mvnw.cmd spring-boot:run
```

## Test

```bash
./mvnw test
```

The production profile requires PostgreSQL environment variables and a JWT secret of at least 32 characters. H2 is test/development-only and is not enabled by the production profile.
