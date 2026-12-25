# Placement Management System

Full-stack university placement management portal built with Java 17, Spring Boot, React, and MySQL. Manage students, companies, placements, analytics, reports, and AI-assisted recommendations.

Project owner and provenance: [@Vikoot](https://github.com/Vikoot). See [AUTHORS.md](AUTHORS.md) and [docs/PROJECT-PROVENANCE.md](docs/PROJECT-PROVENANCE.md).

## Live deployment

- Frontend: [placement-management-system-1-zk5b.onrender.com](https://placement-management-system-1-zk5b.onrender.com/)
- Spring Boot API: [placement-management-system-hpaf.onrender.com](https://placement-management-system-hpaf.onrender.com/)

The production frontend build reads `frontend/.env.production`, which sets `VITE_API_BASE` to the Spring Boot API. The backend CORS configuration allows the frontend origin. For a different deployment, set `VITE_API_BASE` in the frontend service before building; Vite embeds this value in the generated assets.

## Features

- Dashboard and placement analytics
- Student and company management, filters, pagination, and CSV/Excel exports
- Placement assignment and eligibility checks
- Reports, notifications, and admin settings
- Placement predictions, company recommendations, resume analysis, and AI insights
- JWT login with admin, placement officer, and student roles

## Run locally

1. Start MySQL and create a database named `placement_db`. The backend reads `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, and `SPRING_DATASOURCE_PASSWORD`; defaults target local MySQL as `root` with an empty password.
2. From `backend`, run `mvn spring-boot:run`. On this Windows workspace, set `$env:JAVA_TOOL_OPTIONS='-Dfile.encoding=UTF-8'` first because the workspace path contains Japanese characters. The Spring Tools launch target is `com.college.placement.PlacementManagementSystemApplication`.
3. From `frontend`, run `npm ci` once, then `npm run dev`. The local Vite config points to `http://localhost:8081` through `.env.local`.

Local starter accounts created on an empty database: `admin / admin123`, `officer / officer123`, and `student / student123`. Change these before exposing a deployment.

The demo dataset contains 500 students, 80 companies, and 189 placed students to match the dashboard screenshot. It refreshes hourly by default. Refresh behavior and counts are configurable in `backend/src/main/resources/application.properties`.
