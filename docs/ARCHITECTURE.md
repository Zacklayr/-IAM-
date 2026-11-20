# IAM Platform: server architecture

## 1. Scope

The server is a versioned REST API for the university IAM platform. The
frontend consumes the API and never decides authentication, authorization,
group membership, deadlines, grades, or attendance validity on its own.

Base URL:

```text
/api/v1
```

The current repository contains the Spring Boot bootstrap, BCrypt service,
a custom `SecurityFilterChain` (`SecurityConfig.java`), a Thymeleaf web
controller (`WebController.java`) and the frontend-каркас (шаблоны,
стили, JS API-клиент). The modules below are the approved implementation
boundaries for the remaining backend work; they are not claimed to be
implemented yet.

## 2. Modules and ownership

| Module | Responsibility | Primary owner |
|---|---|---|
| `auth` | Registration, login, JWT access/refresh, logout, MFA and lockout | Backend |
| `identity` | Users, profiles, faculties, departments and groups | Backend |
| `access` | Roles, permissions and ABAC object-level checks | Backend + Security/QA |
| `academic` | Courses, lessons, syllabi, assignments, submissions and grades | Backend |
| `attendance` | Short-lived QR sessions and attendance records | Backend + Security/QA |
| `audit` | Append-only security and academic event history | Backend + Security/QA |
| `admin` | Administrative statistics, user/role/policy management | Backend |
| `web` | Role-specific responsive browser UI | Frontend |

Team Lead owns the server boundaries, API compatibility and integration order.
Backend owns implementation of server modules. Cybersecurity/QA owns security
verification and tests. Frontend owns browser UI and must use the API contract.

## 3. Package layout

The backend should use feature-based packages:

```text
com.iam.platform
├── auth
├── identity
├── access
├── academic
├── attendance
├── audit
├── admin
├── common
│   ├── error
│   ├── security
│   └── validation
└── config
```

Each feature may contain `controller`, `service`, `repository`, `entity`,
`dto`, and `mapper` packages. Controllers must not contain business rules.
Repositories must not enforce authorization; service/policy code must do that
with the authenticated principal and resource ownership.

## 4. Authentication and authorization decisions

- Passwords are encoded with the existing BCrypt `PasswordEncoder` bean.
- Access tokens are short-lived JWTs; refresh tokens are rotated, stored as
  hashes, and revocable.
- MFA uses TOTP. The secret is encrypted at rest and never returned by API
  responses.
- A custom `SecurityFilterChain` must replace Spring Boot's generated password.
- Public endpoints are limited to health, registration, login, MFA verification
  and refresh. All other API endpoints require authentication.
- RBAC grants coarse permissions. ABAC additionally checks faculty,
  department, group, course, teacher assignment and object ownership.
- Students can read only their own profile, attendance, submissions and grades.
- Teachers can act only on assigned courses and groups.
- Audit entries are append-only for ordinary users, including administrators.

## 5. Attendance QR flow

1. An authorized teacher opens a lesson and requests a QR session.
2. The server generates a cryptographically random opaque token, stores only
   its hash, binds it to the lesson/group, and sets a short expiry.
3. The web client displays the QR code; the student scans it with the device
   camera and sends the token to the server.
4. The server checks authentication, expiry, revocation, lesson/group
   membership, and whether that student already has a record.
5. The server creates one attendance record and invalidates the session when
   the configured use policy requires it.
6. Creation, rejection, and confirmation are audited.

The token must not contain personal data. A client-side success message is not
evidence of attendance until the server returns a successful response.

## 6. Academic work flow

Teachers create and publish syllabi and assignments only for assigned courses.
Students can read assigned work and submit text/files before the server-side
deadline. Teachers review submissions, comment, request revision, and assign a
score. Grade changes require a reason and create an immutable history record.

Uploaded files require server-side size, content-type, extension, and storage
validation. Files must not be executed or served from an executable path.

## 7. Persistence and migrations

Flyway is the only schema change mechanism. `spring.jpa.hibernate.ddl-auto`
remains `validate` for the local profile. Every entity change requires a
versioned migration and a test against a clean database.

Initial domain migration order:

1. users, roles, permissions, user-role and role-permission relations;
2. faculties, departments, groups, courses and profiles;
3. lessons, QR sessions and attendance records;
4. syllabi, assignments, submissions, reviews, grades and grade history;
5. refresh tokens, MFA secrets, ABAC rules and audit logs.

## 8. Error and observability rules

All API errors use one JSON shape:

```json
{
  "timestamp": "2026-01-01T12:00:00Z",
  "status": 403,
  "code": "ACCESS_DENIED",
  "message": "You are not allowed to access this resource",
  "path": "/api/v1/grades/10"
}
```

Validation errors return `400`; unauthenticated requests return `401`;
authenticated but unauthorized requests return `403`; missing resources return
`404`; conflicts such as duplicate attendance return `409`. Never return
passwords, MFA secrets, refresh tokens, or internal stack traces.

## 9. Integration gates for week 3

- API contract reviewed by Team Lead before controller implementation.
- BCrypt branch changes are present in `main` and tests pass.
- Registration/login and custom security configuration exist before protected
  academic endpoints are accepted.
- Every domain table has a Flyway migration.
- QR, grade, assignment, upload, deadline and object-level authorization tests
  exist before the feature is called complete.
- `mvn clean verify` passes before merge.
