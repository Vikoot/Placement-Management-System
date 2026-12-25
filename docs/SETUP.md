# Local setup

## Requirements

- Java 17
- Maven 3.9+ (or a compatible Maven installation)
- Node.js 20.19+ or 22.12+ and npm
- MySQL 8 for a normal local run

The restored codebase uses **MySQL**. PostgreSQL appeared in an earlier planning prompt, but it is not the configured driver or runtime database here.

## Start the backend

1. Create a local database named `placement_db` in MySQL.
2. In PowerShell, configure credentials as environment variables (do not store real credentials in tracked files), then start Spring Boot:

   ```powershell
   $env:SPRING_DATASOURCE_URL = 'jdbc:mysql://localhost:3306/placement_db'
   $env:SPRING_DATASOURCE_USERNAME = 'your_local_user'
   $env:SPRING_DATASOURCE_PASSWORD = 'your_local_password'
   $env:JAVA_TOOL_OPTIONS = '-Dfile.encoding=UTF-8'
   cd backend
   mvn spring-boot:run
   ```

The API listens on port `8081` locally (`PORT` overrides it). Hibernate updates the local schema on startup. The application seeds demo accounts and default settings when tables are empty. Dataset refresh is enabled by default and replaces generated student, company, placement, notification, resume, and prediction records hourly. Disable it before connecting to a database with records to preserve:

```powershell
$env:SEED_REFRESH_ENABLED = 'false'
```

## Start the frontend

In another PowerShell window:

```powershell
cd frontend
npm ci
npm run dev
```

Open the Vite URL shown in the terminal (normally `http://localhost:5173`). The local `.env.local` targets `http://localhost:8081`. For a production build, set `VITE_API_BASE` before `npm run build`.

## Demo accounts

These are created only when the database has no users:

| Role | Username | Password |
|---|---|---|
| Admin | `admin` | `admin123` |
| Placement officer | `officer` | `officer123` |
| Student | `student` | `student123` |

Change the starter credentials before exposing a deployment. Public registration always assigns `STUDENT`; a submitted role value does not grant staff access.

## Isolated backend verification

The Maven integration tests use `src/test/resources/application-test.properties`, an in-memory H2 database, and Hibernate `create-drop`. They do not connect to MySQL or Render. Run:

```powershell
cd backend
mvn test
```

See [Verification](VERIFICATION.md) for observed results and [API reference](API.md) for routes and access roles.
