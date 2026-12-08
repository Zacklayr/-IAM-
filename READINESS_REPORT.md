# IAM Readiness Report

**Generated:** 2026-12-08T17:04:10Z
**Application:** http://127.0.0.1:8080

## Verdict

**Overall:** PASS

## Checks

| Check | Status | Details |
|---|---|---|
| Maven | PASS | exit=0 tests=76 failures=0 errors=0 skipped=0 |
| Playwright | PASS | exit=0 browser flows passed |
| Application startup | PASS | health=UP |
| Account student | PASS | role dashboard=/student/dashboard |
| Account student2 | PASS | role dashboard=/student/dashboard |
| Account teacher | PASS | role dashboard=/teacher/dashboard |
| Account admin | PASS | role dashboard=/admin/dashboard |
| Account auditor | PASS | role dashboard=/dashboard/role |
| Teacher academic data | PASS | lessons=1 syllabi=1 assignments=1 |
| Student grade data | PASS | grades=1 value=92.50 |
| Missing bearer protection | PASS | status=302 |
| PostgreSQL integration | UNVERIFIED | Docker/PostgreSQL are not guaranteed available; runtime used H2/test profile |

## Implementation audit

See [IMPLEMENTATION_AUDIT.md](IMPLEMENTATION_AUDIT.md) and [DEMO_ACCOUNTS.md](DEMO_ACCOUNTS.md).

## Re-run

```powershell
powershell -ExecutionPolicy Bypass -File .\scripts\check-iam-readiness.ps1
```
