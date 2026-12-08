$ErrorActionPreference = "Stop"

$root = Split-Path -Parent $PSScriptRoot
Set-Location $root
$timestamp = (Get-Date).ToUniversalTime().ToString("yyyy-MM-ddTHH:mm:ssZ")
$baseUrl = "http://127.0.0.1:8080"

$checks = New-Object System.Collections.Generic.List[object]

function Add-Check {
    param(
        [string]$Name,
        [string]$Status,
        [string]$Details
    )
    $checks.Add([PSCustomObject]@{
        Name = $Name
        Status = $Status
        Details = $Details
    })
}

Write-Host "Running Maven verification..."
& mvn -q clean verify
$mavenExit = $LASTEXITCODE
$tests = 0
$failures = 0
$errors = 0
$skipped = 0

Get-ChildItem "target/surefire-reports/*.xml" -ErrorAction SilentlyContinue |
    ForEach-Object {
        $xml = [xml](Get-Content $_.FullName)
        $tests += [int]$xml.testsuite.tests
        $failures += [int]$xml.testsuite.failures
        $errors += [int]$xml.testsuite.errors
        $skipped += [int]$xml.testsuite.skipped
    }

if ($mavenExit -eq 0 -and $failures -eq 0 -and $errors -eq 0) {
    Add-Check "Maven" "PASS" "exit=$mavenExit tests=$tests failures=$failures errors=$errors skipped=$skipped"
} else {
    Add-Check "Maven" "FAIL" "exit=$mavenExit tests=$tests failures=$failures errors=$errors skipped=$skipped"
}

Write-Host "Running Playwright verification..."
& npm test
$playwrightExit = $LASTEXITCODE
if ($playwrightExit -eq 0) {
    Add-Check "Playwright" "PASS" "exit=$playwrightExit browser flows passed"
} else {
    Add-Check "Playwright" "FAIL" "exit=$playwrightExit browser suite returned non-zero"
}

$listening = Get-NetTCPConnection -LocalPort 8080 -State Listen -ErrorAction SilentlyContinue
$appStarted = $false
if (-not $listening) {
    Write-Host "Starting IAM on test/H2 profile..."
    $env:SPRING_PROFILES_ACTIVE = "test"
    $appLog = Join-Path $env:TEMP "iam-readiness-app.log"
    $appProcess = Start-Process -FilePath "mvn.cmd" -ArgumentList "-q","spring-boot:run" `
        -PassThru -WindowStyle Hidden -RedirectStandardOutput $appLog -RedirectStandardError $appLog
    $appStarted = $true
}

$ready = $false
for ($i = 0; $i -lt 60; $i++) {
    try {
        $health = Invoke-RestMethod -Uri "$baseUrl/actuator/health" -Method Get -TimeoutSec 3
        if ($health.status -eq "UP") {
            $ready = $true
            break
        }
    } catch {}
    Start-Sleep -Milliseconds 1000
}

if ($ready) {
    Add-Check "Application startup" "PASS" "health=UP"
} else {
    Add-Check "Application startup" "FAIL" "health endpoint was not ready"
}

if ($ready) {
    foreach ($account in @(
        @{Name="student"; Expected="/student/dashboard"},
        @{Name="student2"; Expected="/student/dashboard"},
        @{Name="teacher"; Expected="/teacher/dashboard"},
        @{Name="admin"; Expected="/admin/dashboard"},
        @{Name="auditor"; Expected="/dashboard/role"}
    )) {
        try {
            $session = New-Object Microsoft.PowerShell.Commands.WebRequestSession
            $loginBody = (@{username=$account.Name; password="Demo1234"} | ConvertTo-Json -Compress)
            $login = Invoke-RestMethod -WebSession $session -Uri "$baseUrl/api/auth/login" `
                -Method Post -ContentType "application/json" -Body $loginBody

            $dashboard = Invoke-WebRequest -UseBasicParsing -WebSession $session `
                -Uri "$baseUrl/dashboard" -MaximumRedirection 5
            $actualPath = $dashboard.BaseResponse.ResponseUri.AbsolutePath

            if ($actualPath -eq $account.Expected) {
                Add-Check "Account $($account.Name)" "PASS" "role dashboard=$actualPath"
            } else {
                Add-Check "Account $($account.Name)" "FAIL" "expected=$($account.Expected) actual=$actualPath"
            }
        } catch {
            Add-Check "Account $($account.Name)" "FAIL" $_.Exception.Message
        }
    }

    try {
        $teacherLogin = Invoke-RestMethod -Uri "$baseUrl/api/auth/login" -Method Post `
            -ContentType "application/json" -Body '{"username":"teacher","password":"Demo1234"}'
        $headers = @{ Authorization = "Bearer $($teacherLogin.accessToken)" }
        $lessons = Invoke-RestMethod -Uri "$baseUrl/api/lessons" -Headers $headers
        $syllabi = Invoke-RestMethod -Uri "$baseUrl/api/syllabi" -Headers $headers
        $assignments = Invoke-RestMethod -Uri "$baseUrl/api/assignments" -Headers $headers
        if ($lessons.Count -gt 0 -and $syllabi.Count -gt 0 -and $assignments.Count -gt 0) {
            Add-Check "Teacher academic data" "PASS" "lessons=$($lessons.Count) syllabi=$($syllabi.Count) assignments=$($assignments.Count)"
        } else {
            Add-Check "Teacher academic data" "FAIL" "one or more demo collections are empty"
        }
    } catch {
        Add-Check "Teacher academic data" "FAIL" $_.Exception.Message
    }

    try {
        $studentLogin = Invoke-RestMethod -Uri "$baseUrl/api/auth/login" -Method Post `
            -ContentType "application/json" -Body '{"username":"student","password":"Demo1234"}'
        $headers = @{ Authorization = "Bearer $($studentLogin.accessToken)" }
        $grades = Invoke-RestMethod -Uri "$baseUrl/api/grades" -Headers $headers
        if ($grades.Count -gt 0) {
            Add-Check "Student grade data" "PASS" "grades=$($grades.Count) value=$($grades[0].value)"
        } else {
            Add-Check "Student grade data" "FAIL" "grades collection is empty"
        }
    } catch {
        Add-Check "Student grade data" "FAIL" $_.Exception.Message
    }

    try {
        $unauthenticatedResponse = Invoke-WebRequest -UseBasicParsing `
            -Uri "$baseUrl/api/users/me" -Method Get -MaximumRedirection 0 `
            -TimeoutSec 5 -ErrorAction SilentlyContinue
        $status = [int]$unauthenticatedResponse.StatusCode

        if ($status -in 302,401,403) {
            Add-Check "Missing bearer protection" "PASS" "status=$status"
        } else {
            Add-Check "Missing bearer protection" "FAIL" "status=$status"
        }
    } catch {
        $status = [int]$_.Exception.Response.StatusCode
        if ($status -in 302,401,403) {
            Add-Check "Missing bearer protection" "PASS" "status=$status"
        } else {
            Add-Check "Missing bearer protection" "FAIL" "status=$status"
        }
    }
}

Add-Check "PostgreSQL integration" "UNVERIFIED" "Docker/PostgreSQL are not guaranteed available; runtime used H2/test profile"

$failCount = @($checks | Where-Object { $_.Status -eq "FAIL" }).Count
$partialCount = @($checks | Where-Object { $_.Status -eq "PARTIAL" }).Count
if ($failCount -eq 0) {
    $overall = "PASS"
} else {
    $overall = "FAIL"
}

$report = @(
    "# IAM Readiness Report",
    "",
    "**Generated:** $timestamp",
    "**Application:** $baseUrl",
    "",
    "## Verdict",
    "",
    "**Overall:** $overall",
    "",
    "## Checks",
    "",
    "| Check | Status | Details |",
    "|---|---|---|"
)

foreach ($check in $checks) {
    $detail = ($check.Details -replace "\|", "\/")
    $report += "| $($check.Name) | $($check.Status) | $detail |"
}

$report += ""
$report += "## Implementation audit"
$report += ""
$report += "See [IMPLEMENTATION_AUDIT.md](IMPLEMENTATION_AUDIT.md) and [DEMO_ACCOUNTS.md](DEMO_ACCOUNTS.md)."
$report += ""
$report += "## Re-run"
$report += ""
$report += '```powershell'
$report += 'powershell -ExecutionPolicy Bypass -File .\scripts\check-iam-readiness.ps1'
$report += '```'

Set-Content -Path "READINESS_REPORT.md" -Value ($report -join "`n") -Encoding UTF8

Write-Host ""
Write-Host "Overall: $overall"
Write-Host "Report: $root\READINESS_REPORT.md"

if ($overall -eq "FAIL") {
    exit 1
}
