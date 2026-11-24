
# IAM Platform — Security Test Plan

## 1. Developer Role

Developer: Bolyssov Darkhan

Role: Biometric and Cybersecurity Developer

Responsibilities:
- Authentication security
- Password protection
- Multi-factor authentication
- JWT security
- Role-based access control
- Attribute-based access control
- Security testing
- Vulnerability analysis

## 2. Security Threat Model

| Threat | Risk | Protection |
|---|---|---|
| Password theft | Account compromise | BCrypt hashing |
| JWT modification | Unauthorized access | JWT signature validation |
| Refresh token theft | Session compromise | SHA-256 token hashing |
| Brute-force login | Account compromise | Account lockout |
| Excessive requests | Service overload | Rate limiting |
| Unauthorized access | Data exposure | RBAC and ABAC |
| Invalid MFA code | Unauthorized login | TOTP verification |
| QR token reuse | Duplicate attendance | Token reuse check |
| Expired QR code | Invalid attendance | Expiration validation |
| Unauthorized grading | Grade manipulation | Assignment permission checks |

## 3. Implemented Security Components

### BCrypt
Passwords are hashed using BCrypt with strength 12.

### JWT
JWT tokens are signed and validated. The default access token lifetime is 15 minutes.

### Refresh Token
Refresh tokens are generated randomly. Only their SHA-256 hashes are stored.

### MFA / TOTP
The service generates TOTP secrets and verifies one-time codes.

### Account Lockout
The service blocks login attempts after five failed attempts for 15 minutes.

### Rate Limiting
The service allows up to 10 requests per client during a 60-second window.

### Audit Log
The service records usernames, actions, statuses and timestamps.

### RBAC
Access is checked according to STUDENT, TEACHER and ADMIN roles.

### ABAC
Access decisions depend on user IDs, teacher ownership and student groups.

### QR Attendance
The service checks QR expiration, signature validity, group matching, student identity and token reuse.

### Assignment Security
The service checks submission deadlines, duplicate submissions and teacher grading permissions.

## 4. Automated Testing

Command:

mvn clean test

Latest test result:

- Tests run: 67
- Failures: 0
- Errors: 0
- Skipped: 0
- Build: SUCCESS

## 5. Security Limitations and Future Improvements

- Connect security services to actual authentication endpoints.
- Store audit logs persistently in PostgreSQL.
- Use persistent storage for account lockout.
- Integrate rate limiting with HTTP filters.
- Encrypt stored TOTP secrets.
- Integrate RBAC and ABAC with Spring Security.
- Implement persistent QR attendance records and cryptographic QR signature verification.
- Implement secure assignment file uploads and database storage.
- Verify PostgreSQL migrations and database permissions.

## 6. Conclusion

The project includes security services and automated tests for authentication, authorization, MFA, QR attendance and assignment permissions.

The current test suite contains 67 tests, all passing.

Further integration with REST APIs and PostgreSQL is required before production deployment.
