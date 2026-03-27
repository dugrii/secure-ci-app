# Secure CI Application

A Java Spring Boot application demonstrating a secure, automated Continuous Integration
pipeline with code quality enforcement, security scanning, and container hardening.

## Repository Setup

### Protected Branches

Branch protection rules are configured on **GitHub** under:
`Settings → Branches → Branch Protection Rules`

Rules enforced on `main` and `develop`:
- ✅ Require pull request reviews before merging (minimum 1 reviewer)
- ✅ Dismiss stale reviews when new commits are pushed
- ✅ Require status checks to pass (Build, Lint, Test, SAST, Docker)
- ✅ Require branches to be up to date before merging
- ✅ No direct pushes — all changes via Pull/Merge Request
- ✅ Restrict who can push to matching branches

### Pre-Commit Hook (Checkstyle)

```bash
cp .husky/pre-commit .git/hooks/pre-commit
chmod +x .git/hooks/pre-commit
```

This runs Checkstyle on every `git commit`, preventing style violations from entering the repo.

## CI Pipeline Stages

| Stage | Tool | Purpose |
|-------|------|---------|
| Build | Maven | Compile source code |
| Lint | Checkstyle | Enforce code formatting |
| Test | JUnit 5 + JaCoCo | Unit tests + coverage ≥ 70% |
| SAST | SpotBugs + FindSecBugs | Static security analysis |
| Docker | Trivy | Container vulnerability scan |
| Push | Docker Hub | Publish image (main branch only) |

## Docker — Local Deployment

### Build and Run

```bash
# Build the application JAR
mvn package -DskipTests

# Build the Docker image
docker build -t secure-ci-app:latest .

# Run with secrets injected via environment variables (NEVER hardcode)
docker run -d \
  --name secure-ci-app \
  -p 8080:8080 \
  -e DB_PASSWORD="${MY_DB_PASSWORD}" \
  -e API_KEY="${MY_API_KEY}" \
  secure-ci-app:latest

# View logs
docker logs secure-ci-app

# Check health
curl http://localhost:8080/actuator/health
```

### Docker Security Hardening Applied

- Multi-stage build (builder → runtime)
- Minimal base image: `eclipse-temurin:17-jre-alpine`
- Non-root user: `appuser` (UID 1001)
- No secrets in image — environment variables only
- Filesystem permissions: 550 for /app, 440 for JAR
- dumb-init for proper PID 1 signal handling
- Health check configured

## API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | /api/tasks | List all tasks |
| GET | /api/tasks/{id} | Get task by ID |
| POST | /api/tasks | Create new task |
| PUT | /api/tasks/{id} | Update task |
| DELETE | /api/tasks/{id} | Delete task |
| GET | /actuator/health | Health check |

## Running Tests Locally

```bash
# Run tests with coverage report
mvn test jacoco:report

# View coverage report
open target/site/jacoco/index.html

# Run Checkstyle
mvn checkstyle:check

# Run SpotBugs SAST
mvn spotbugs:check
```

## Project Structure

```
secure-ci-app/
├── .github/
│   └── workflows/
│       └── ci.yml              # GitHub Actions CI pipeline
├── src/
│   ├── main/java/com/secureapp/
│   │   ├── SecureCiApplication.java
│   │   ├── controller/TaskController.java
│   │   ├── model/Task.java
│   │   └── service/TaskService.java
│   └── test/java/com/secureapp/
│       └── service/TaskServiceTest.java
├── .husky/pre-commit           # Pre-commit hook
├── checkstyle.xml              # Checkstyle rules
├── Dockerfile                  # Multi-stage hardened Dockerfile
├── pom.xml                     # Maven build + plugins
└── README.md
```
