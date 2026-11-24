# IAM Platform — Threat Model

## Scope

Текущий scope — security service layer и будущий `/api/v1` backend. Security
services уже реализованы и покрыты unit-тестами, но не подключены к auth REST,
HTTP filters и полноценной доменной БД.

## Threats and controls

| Угроза | Текущий контроль | Ограничение |
|---|---|---|
| Password theft | BCrypt cost 12 | User persistence и register/login отсутствуют |
| JWT tampering/expiry | JJWT signature and expiration checks | Нет JWT authentication filter |
| Refresh-token theft | Random token, SHA-256 hash, revoke/expiry, Flyway V2 | Нет REST rotation endpoint |
| Brute-force login | 5 failures / 15-minute lockout service | Не подключено к login endpoint, in-memory |
| Request abuse | 10 requests / 60-second client window | Не подключено к HTTP filter, in-memory |
| Unauthorized grades/assignments | Role and ownership checks | Нет domain entities и REST authorization |
| Invalid MFA | TOTP secret/code verification | Нет secret persistence и MFA endpoints |
| QR replay/forgery | expiry, signature flag, group/student match, one-time token set | Нет persistent attendance record и cryptographic QR creation |
| Audit tampering | Append-only in-memory event list | Нет PostgreSQL audit table и API |
| Late/duplicate submission | deadline and duplicate checks | In-memory assignment state, нет submission entity |

## Security invariants

- Нельзя доверять роли, user id, группе или времени из frontend.
- Access control должен проверяться на сервере до чтения/изменения объекта.
- Refresh tokens и audit events не должны храниться в открытом виде там, где
  требуется hash/append-only storage.
- QR attendance должна быть idempotent и защищена от повторного использования.
- Секрет `JWT_SECRET` не коммитится; production должен передавать его через
  secret store/environment.

## Required security gates

1. Подключить security services к реальным auth/academic controllers.
2. Перенести lockout, rate limit, audit и QR state из in-memory в согласованную
   persistent/distributed стратегию.
3. Добавить security integration tests на Spring MockMvc и PostgreSQL.
4. Проверить migration permissions и секреты в CI/deployment.
