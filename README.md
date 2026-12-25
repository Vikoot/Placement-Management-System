# Placement Management System

A full-stack university placement office portal for managing student records, company eligibility, placement activity, outcomes, and reporting. It combines a Java 17 and Spring Boot REST API with a React interface and a MySQL database.

Owned and maintained by [Vikoot](https://github.com/Vikoot). See [AUTHORS.md](AUTHORS.md) and [project provenance](docs/PROJECT-PROVENANCE.md).

## Live application

- **Web app:** [placement-management-system-1-zk5b.onrender.com](https://placement-management-system-1-zk5b.onrender.com/)
- **Spring Boot API:** [placement-management-system-hpaf.onrender.com](https://placement-management-system-hpaf.onrender.com/)

The frontend is configured to call the Spring API using `VITE_API_BASE`. The deployed value is set in `frontend/.env.production`; the backend CORS configuration allows the deployed frontend origin.

## What the application does

The placement office can keep a searchable student directory, maintain employer profiles and eligibility rules, review eligible students, run placement matching, record offers, and inspect summary analytics. Data tables support paging, filtering, sorting, and CSV or Excel export. The dashboard and reports show placement outcomes by branch and company.

The application also includes notifications, configurable placement settings, deterministic placement predictions and company recommendations, resume analysis, and optional AI query/insight features. OpenAI-backed behavior requires an API key. This restored project does not currently implement job drives or student applications, so those workflows are not represented as available features.

### Typical workflow

1. Sign in with an admin or placement-officer account.
2. Add or update students and company profiles, including CGPA, branches, skills/eligibility details, and backlog limits.
3. Filter the directory and inspect which students meet a company’s eligibility criteria.
4. Run placement matching or assign an offer, then review placed students and outcome reports.
5. Use dashboard analytics, notifications, and settings to monitor the placement cycle.

### Main areas

| Area | What it provides |
|---|---|
| Dashboard | Student totals, placement summaries, charts, quick links, and resume analysis entry point. |
| Students | Create, edit, delete, search, filter, sort, paginate, export, predict, and request recommendations. |
| Companies | Maintain company roles and eligibility criteria, review eligible students, and export company data. |
| Placement | Run standard or smart matching, assign offers, and review placement records. |
| Reports | Download placement, company-wise, and branch-wise CSV summaries. |
| Notifications | Review notification items and mark them read. |
| AI Insights | View enabled insights and ask natural-language questions where configured. |
| Settings | Configure placement constraints, theme, and AI feature switches. |

## Screenshots

The dashboard/settings capture below is the user-provided visual reference for this restored project. It shows the dashboard counts and part of the settings screen; the crop does not show the entire page.

![Placement dashboard totals and settings panel](docs/screenshots/historical-dashboard-settings-reference.png)

This second image is a user-provided Render deployment log capture associated with the project. It documents a deployment attempt, not an application screen.

![Render deployment log for the placement management service](docs/screenshots/historical-render-deployment-reference.png)

## Technology and architecture

- **Frontend:** React 18, Vite, and Recharts
- **Backend:** Java 17, Spring Boot 3.2, Spring Web, Spring Security, Spring Data JPA, and Hibernate
- **Database:** MySQL
- **Authentication:** JWT with admin, placement-officer, and student roles
- **Exports and files:** CSV, XLSX, and resume upload/analysis

The backend is organized into controller, service, repository, entity/model, DTO, and security layers. The frontend calls the API through `frontend/src/api.js`. Protected endpoints require a bearer token from login or registration. Public registration always creates a student account; staff roles come from provisioned accounts.

### Role summary

| Role | Typical access |
|---|---|
| Admin | Manage records and placements, view reports, and change system settings. |
| Placement officer | Manage student/company records and placement activity. |
| Student | View authenticated information and use student-facing prediction/recommendation features. |

The API’s exact route and authorization reference is in [docs/API.md](docs/API.md).

## Run locally

### Requirements

- Java 17
- Maven
- Node.js and npm
- MySQL 8

### Start the backend

Create a local database named `placement_db`, then from PowerShell:

```powershell
$env:SPRING_DATASOURCE_URL = 'jdbc:mysql://localhost:3306/placement_db'
$env:SPRING_DATASOURCE_USERNAME = 'your_local_user'
$env:SPRING_DATASOURCE_PASSWORD = 'your_local_password'
$env:JAVA_TOOL_OPTIONS = '-Dfile.encoding=UTF-8'
cd backend
mvn spring-boot:run
```

The API listens on port `8081` locally (`PORT` overrides it). Environment variables keep local database credentials out of source control.

### Start the frontend

In a second PowerShell window:

```powershell
cd frontend
npm ci
npm run dev
```

Open the local Vite URL shown in the terminal, normally `http://localhost:5173`. `frontend/.env.local` points the frontend to `http://localhost:8081`.

### Local demo accounts

These accounts are created when the database has no users:

| Role | Username | Password |
|---|---|---|
| Admin | `admin` | `admin123` |
| Placement officer | `officer` | `officer123` |
| Student | `student` | `student123` |

Change these starter passwords before exposing a deployment. Dataset generation refreshes demo records hourly by default. Disable `seed.refresh.enabled` before connecting to a database containing records you want to preserve.

## Documentation and verification

- [Setup and configuration](docs/SETUP.md)
- [REST API reference](docs/API.md)
- [Verification record and known limitations](docs/VERIFICATION.md)
- [Screenshot notes](docs/SCREENSHOTS.md)

The backend tests use an isolated in-memory H2 database. See the verification record for which checks passed and which still need a working API environment.
