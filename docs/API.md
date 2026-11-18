# IAM Platform API contract

This is the Team Lead's initial contract for backend and frontend integration.
All routes are relative to `/api/v1`. Request and response DTOs may gain
backward-compatible fields, but existing field meanings and error semantics
must not be changed without review.

## Authentication

| Method | Route | Access | Purpose |
|---|---|---|---|
| POST | `/auth/register` | Public | Create an account |
| POST | `/auth/login` | Public | Verify credentials and begin MFA if required |
| POST | `/auth/mfa/verify` | Public with challenge | Verify TOTP challenge and issue tokens |
| POST | `/auth/refresh` | Public with refresh token | Rotate refresh token and issue access token |
| POST | `/auth/logout` | Authenticated | Revoke the current refresh token |
| POST | `/auth/mfa` | Authenticated | Begin or confirm TOTP setup |

Successful token responses contain `accessToken`, `refreshToken`,
`accessTokenExpiresAt`, and `mfaRequired` where applicable. Passwords and MFA
secrets are never returned.

## Identity and access

| Method | Route | Access | Purpose |
|---|---|---|---|
| GET | `/me` | Authenticated | Current user and effective roles |
| PATCH | `/me` | Authenticated | Update allowed own profile fields |
| GET | `/users` | Permission-scoped | Search users within ABAC scope |
| GET | `/roles` | Permission-scoped | List roles |
| POST | `/roles` | Admin permission | Create a role |
| PUT | `/users/{userId}/roles` | Admin permission | Assign roles |

Object access must be checked in the service layer, not only by hiding a UI
button.

## Lessons and attendance

| Method | Route | Access | Purpose |
|---|---|---|---|
| POST | `/lessons` | Assigned teacher | Create a lesson |
| GET | `/lessons` | Scope-dependent | List lessons |
| POST | `/lessons/{lessonId}/attendance-qr` | Assigned teacher | Open a short-lived QR session |
| POST | `/attendance/confirm` | Student | Confirm attendance with scanned token |
| GET | `/me/attendance` | Student | Read own attendance |
| GET | `/lessons/{lessonId}/attendance` | Assigned teacher/admin scope | Read lesson attendance |

`POST /attendance/confirm` request:

```json
{
  "token": "opaque-token-from-camera-scan"
}
```

The server rejects expired, revoked, reused, malformed, wrong-lesson, and
wrong-group tokens. A duplicate confirmation returns `409`.

## Syllabi, assignments and submissions

| Method | Route | Access | Purpose |
|---|---|---|---|
| POST | `/courses/{courseId}/syllabi` | Assigned teacher | Create syllabus |
| PUT | `/syllabi/{syllabusId}` | Assigned teacher | Edit draft syllabus |
| POST | `/syllabi/{syllabusId}/publish` | Assigned teacher | Publish syllabus |
| GET | `/courses/{courseId}/syllabus` | Assigned student/staff | Read syllabus |
| POST | `/syllabi/{syllabusId}/assignments` | Assigned teacher | Create assignment |
| GET | `/assignments/{assignmentId}` | Assigned student/teacher | Read assignment |
| POST | `/assignments/{assignmentId}/submissions` | Assigned student | Submit text/file |
| GET | `/assignments/{assignmentId}/submissions` | Assigned teacher | Review submissions |
| POST | `/submissions/{submissionId}/review` | Assigned teacher | Comment, score or request revision |

The server, not the browser, checks course membership and `dueAt`. A late
submission is rejected or marked late according to the final product decision;
the chosen policy must be consistent across API and UI.

## Grades and audit

| Method | Route | Access | Purpose |
|---|---|---|---|
| GET | `/me/grades` | Student | Read own grades |
| POST | `/courses/{courseId}/grades` | Assigned teacher | Create grade |
| PATCH | `/grades/{gradeId}` | Assigned teacher | Change grade with reason |
| GET | `/grades/{gradeId}/history` | Student/authorized staff | Read grade history |
| GET | `/audit-events` | Audit/security scope | Read immutable audit events |

Grade change request:

```json
{
  "value": 85,
  "reason": "Correction after re-checking the submission"
}
```

## Common requirements

- JSON requests/responses use UTF-8 and ISO-8601 timestamps.
- Validation errors return `400`, authentication errors `401`, authorization
  errors `403`, missing resources `404`, and duplicate/conflicting operations
  `409`.
- Every protected route receives the authenticated principal from the server
  security context.
- API documentation must be updated together with contract changes.
