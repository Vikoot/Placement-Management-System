# REST API reference

Base URL locally: `http://localhost:8081`. Production API: `https://placement-management-system-hpaf.onrender.com`.

Protected routes require `Authorization: Bearer <token>` from `/auth/login` or `/auth/register`. JSON requests use `Content-Type: application/json`. Successful list endpoints return Spring Data `Page` JSON (`content`, `totalElements`, `totalPages`, `number`, and paging metadata). Error bodies are not yet normalized into one shared schema.

## Authentication

| Method | Path | Access | Behavior |
|---|---|---|---|
| POST | `/auth/login` | Public | Accepts `username`, `password`; returns `token`, `role`, and `username`. |
| POST | `/auth/register` | Public | Accepts `username`, `password`; creates a student account. Duplicate username returns 409; missing values return 400. |

## Students

| Method | Path | Access | Behavior |
|---|---|---|---|
| GET | `/students` | Any authenticated role | Paged list. Filters: `name`, `branch`, `placed` (`all`, `yes`/`true`, `no`/other), `cgpaMin`, `cgpaMax`, `companyName`. Paging: `page`, `size`, `sort`, `dir`. |
| POST | `/students/add` | Admin or placement officer | Create a student. Required: `name`, valid `email`, `branch`, nonnegative `cgpa`, and nonnegative `backlogs`. |
| PUT | `/students/{id}` | Admin or placement officer | Update profile; returns 404 when absent. |
| DELETE | `/students/{id}` | Admin or placement officer | Delete student; returns 204. |
| GET | `/students/export/csv` | Authenticated | Download filtered CSV using student filters. |
| GET | `/students/export/excel` | Authenticated | Download filtered XLSX using student filters. |

## Companies

| Method | Path | Access | Behavior |
|---|---|---|---|
| GET | `/companies` | Authenticated | Paged list with `name`, `minCgpa`, `page`, `size`, `sort`, `dir`. |
| POST | `/companies/add` | Admin or placement officer | Create company profile. |
| PUT | `/companies/{id}` | Admin or placement officer | Update profile; returns 404 when absent. |
| GET | `/companies/{id}/eligible-students` | Authenticated | Return students meeting company eligibility. |
| GET | `/companies/export/csv` | Authenticated | Download CSV; filters `name`, `minCgpa`. |
| GET | `/companies/export/excel` | Authenticated | Download XLSX; filters `name`, `minCgpa`. |

## Placements, analytics, reports, and notifications

| Method | Path | Access | Behavior |
|---|---|---|---|
| GET | `/placement/run/{companyId}` | Authenticated | Run matching and return count. This mutates placement data despite using GET. |
| GET | `/placement/placed` | Authenticated | List placed students. |
| POST | `/placement/assign` | Admin or placement officer | Assign using a `PlacementAssignRequest`; invalid/duplicate assignment returns 400. |
| GET | `/placement/all` | Authenticated | List placement records. |
| POST | `/placement/smart-run` | Admin or placement officer | Run smart matching and return count. |
| GET | `/analytics/overview` | Authenticated | Average CGPA and placement percentage. |
| GET | `/analytics/students-per-branch` | Authenticated | Counts grouped by branch. |
| GET | `/analytics/placed-per-company` | Authenticated | Placement counts grouped by company. |
| GET | `/analytics/insights` | Authenticated | Placement insights; may report disabled according to settings. |
| GET | `/reports/placement-stats.csv` | Authenticated | Download placement summary CSV. |
| GET | `/reports/company-wise.csv` | Authenticated | Download company-wise CSV. |
| GET | `/reports/branch-wise.csv` | Authenticated | Download branch-wise CSV. |
| GET | `/notifications` | Authenticated | List notifications. |
| GET | `/notifications/unread` | Authenticated | List unread notifications. |
| POST | `/notifications/mark-read/{id}` | Admin or placement officer | Mark read; returns 404 when absent. |

## Settings, admin, and AI

| Method | Path | Access | Behavior |
|---|---|---|---|
| GET | `/settings` | Authenticated | Read system settings. |
| PUT | `/settings` | Admin | Update system settings. |
| GET | `/admin/status` | Authenticated | Get data and service status. |
| POST | `/admin/refresh-dataset` | Admin or placement officer | Replace generated demo records. |
| GET | `/ai/predict/{studentId}` | Authenticated | Calculate/store placement prediction; 403 if disabled, 404 if student missing. |
| GET | `/ai/recommend/{studentId}` | Authenticated | Recommend companies; 403 if disabled, 404 if student missing. |
| POST | `/ai/analyze-resume` | Authenticated | Multipart `file` and optional `studentId`; 403 if disabled. |
| POST | `/ai/query` | Admin or placement officer | Accepts `query` and optional `limit`; 403 if disabled. |
| GET | `/ai/test` | Public | Check optional OpenAI integration configuration. |
| POST | `/resumes/upload` | Authenticated | Resume upload endpoint. |

## Authorization summary and notes

- Public: `/auth/**`, `GET /ai/test`.
- Any authenticated role: list/read routes, analytics, exports, and reports.
- Admin and placement officer: student/company writes, placement assignment/smart run, dataset refresh, notification write, and AI query.
- Admin only: `PUT /settings`.
- Public registration cannot grant staff access.
- The legacy `GET /placement/run/{companyId}` is mutating; changing it to POST should be handled as an API compatibility change.
- Swagger/OpenAPI is not currently configured. This hand-maintained reference follows controller route annotations and security rules.
