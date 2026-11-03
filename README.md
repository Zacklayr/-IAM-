# -IAM-
# Университеттің жеке басты сәйкестендіру және рұқсат басқару платформасы (IAM)

Университет қызметкерлері мен студенттері үшін бір кіру нүктесі арқылы жұмыс істейтін веб-платформа. Жүйе пайдаланушыны сәйкестендіреді, оның рөліне қарай қолжетімділікті береді және барлық маңызды әрекеттерді аудит журналында тіркейді.

**Жоба кезеңі:** жобалау және іске асыру  
**Негізгі технологиялар:** Java 17+, Spring Boot, Spring Security, Thymeleaf, PostgreSQL, jjwt  
**Интерфейс:** Веб-интерфейс (Thymeleaf)

## 1. Жоба мақсаты

Университетте әр жүйеге бөлек логин мен құпия сөзбен кіру қиын әрі қауіпсіз емес. Бұл платформа барлық сервистерге ортақ сәйкестендіру қызметін ұсынады: пайдаланушылар бір рет кіреді, көпфакторлы аутентификация арқылы қосымша қорғалады, ал рұқсаттар рөл және саясат ережелері арқылы басқарылады.

Жоба оқу мақсатында әзірленеді. Ол кәсіптік IAM шешімдерін (Keycloak, Okta және т.б.) толық алмастыруға арналмаған.

## 2. Негізгі міндеттер

- Пайдаланушыларды тіркеу және жүйеге кіру.
- Құпия сөздерді BCrypt арқылы қауіпсіз сақтау.
- TOTP арқылы көпфакторлы аутентификацияны (MFA) іске асыру.
- JWT access және refresh токендерін беру және жаңарту.
- RBAC (рөлге негізделген) және қарапайым ABAC (атрибутқа негізделген) ережелерін қолдану.
- Кіру әрекеттерін шектеу (мысалы, көп қате әрекеттен кейін уақытша бloq).
- Әкімші панелі арқылы пайдаланушыларды және рөлдерді басқару.
- Аудит журналы мен есеп беру.
- JUnit 5 арқылы тестілеу және GitHub Actions арқылы автоматты тексеру.

## 3. Жоспарланған функциялар

- [ ] Пайдаланушыны тіркеу және кіру (BCrypt құпия сөздері)
- [ ] TOTP арқылы көпфакторлы аутентификация (MFA)
- [ ] JWT access/refresh токендері
- [ ] Рөлдер мен рұқсаттарды басқару (RBAC)
- [ ] Қарапайым ABAC ережелері (уақыт, құрылғы немесе IP бойынша шектеу)
- [ ] Кіру әрекеттерін шектеу (rate limiting)
- [ ] Әкімші панелі
- [ ] Веб-интерфейс (Thymeleaf)
- [ ] Аудит журналы және есептер
- [ ] JUnit 5 тестілері (кемінде 20 тест)
- [ ] GitHub Actions CI workflow

> Бұл — жоспарланған функциялар. Тек іске асырылып, тексерілген мүмкіндіктер ғана орындалды деп белгіленеді.

## 4. Рөлдер мен рұқсаттар

Жүйеде рөлдер мен олардың құқықтары құжатталып, әкімші арқылы өзгертіледі. Негізгі рөлдер мысалы ретінде:

| Рөл | Құқықтары |
|---|---|
| Студент | Өз профилін көру, MFA баптау, өз аудит жазбаларын көру |
| Оқытушы | Студенттер тізімін көру (рұқсат шегінде), өз деректерін басқару |
| Әкімші | Пайдаланушыларды, рөлдерді және ABAC ережелерін басқару, аудитті қарау |

## 5. Технологиялық стек

| Технология | Қолданылуы |
|---|---|
| Java 17+ | Негізгі бағдарламалау тілі |
| Spring Boot | Серверлік қолданба негізі |
| Spring Security | Аутентификация және авторизация |
| JWT (jjwt) | Access және refresh токендері |
| Thymeleaf | Веб-интерфейс беттерін генерациялау |
| PostgreSQL | Пайдаланушылар, рөлдер және аудит деректерін сақтау |
| JUnit 5 | Автоматты тестілеу |
| Maven | Жобаны құрастыру және тәуелділіктер |
| Git және GitHub | Нұсқаларды басқару |
| GitHub Actions | CI құрастыруы мен тесттері |

## 6. Архитектура

Жүйе бірнеше модульден тұрады:

1. **Аутентификация қызметі** — тіркеу, кіру, MFA, JWT токендерін беру және жаңарту.
2. **Рөл және саясат басқармасы** — RBAC рөлдері, рұқсаттар және ABAC ережелері.
3. **Веб-интерфейс** — пайдаланушы беттері, кіру формалары және әкімші панелі.
4. **Аудит және есеп** — кіру мен өзгерістерді тіркеу және есептер шығару.

Барлық сұраныстар алдымен аутентификация қабатынан өтеді. Рұқсат тексерісі әр қорғалған ресурста Spring Security арқылы орындалады.

## 7. Жұмыс принципі

1. Пайдаланушы логин мен құпия сөзін енгізеді.
2. Жүйе құпия сөзді BCrypt хэшімен салыстырады.
3. Егер MFA қосылған болса, пайдаланушыдан TOTP коды сұралады.
4. Сәтті аутентификациядан кейін жүйе access және refresh токендерін береді.
5. Әр сұраныста access токен тексеріледі, рөл мен ABAC ережелері қолданылады.
6. Кіру әрекеті, сәтсіз әрекеттер және рөл өзгерістері аудит журналына жазылады.

## 8. Жоба құрылымы

```text
IAM-Platform/
├── docs/
│   ├── ARCHITECTURE.md
│   └── API.md
├── src/
│   ├── main/java/
│   ├── main/resources/templates/
│   └── test/java/
├── .github/workflows/
├── .gitignore
├── LICENSE
├── README.md
└── pom.xml
```

Бұл — жоспарланған құрылым; модульдер әзірленген сайын қосылады.

## 9. Қауіпсіздік және шектеулер

- Құпия сөздер ашық түрде сақталмайды, тек BCrypt хэшімен сақталады.
- JWT құпия кілттері және дерекқор паролі репозиторийге түспейді; олар айнымалы орта (environment variables) арқылы беріледі.
- Access токеннің қолданылу мерзімі қысқа, refresh токен жаңартылады.
- MFA құпия кілттері қорғалған түрде сақталады.
- Аудит журналы өзгертілмейтін түрде жазылады.
- Бұл жүйе өндірістік деңгейдегі қауіпсіздік аудитінің орнын басмайды; оқу мақсатындағы шектеулер құжатта көрсетіледі.

## 10. Тестілеу және CI

- Жобада кемінде 20 JUnit 5 тесті жазылады (аутентификация, токендер, рөл тексерісі, ABAC ережелері).
- Әр pull request GitHub Actions арқылы автоматты тексеріледі.
- Тесттер өтпейінше main тармағына қосу мүмкін емес.

## 11. Git жұмыс процесі

- Тармақтар: `main` (тұрақты нұсқа) және `develop` (жұмыс тармағы). Жұмыс `feature/*` тармақтарында жүргізіледі.
- `main` тармағына тек pull request арқылы кіруге болады, оған кемінде бір командалас тексеру (code review) қажет.
- Issues мен Trello карточкалары өзара байланыстырылады.
- Құпия деректер (кілттер, парольдер) репозиторийге түспейді.

## 12. Әзірлеу күйі

Қазіргі кезең — талаптарды талдау, архитектураны жобалау және іске асыруды бастау. Нақты іске асырылу күйі осы README-дегі тапсырмалар арқылы жаңартылады.
## 1. Use Case диаграммасы

```mermaid
flowchart LR
    U([Пайдаланушы])
    A([Әкімші])
    subgraph IAM[IAM платформасы]
        UC1([Тіркелу])
        UC2([Жүйеге кіру])
        UC3([MFA баптау])
        UC4([MFA кодын растау])
        UC5([Токенді жаңарту])
        UC6([Профильді көру])
        UC7([Рөлдерді басқару])
        UC8([ABAC ережелерін басқару])
        UC9([Пайдаланушыларды басқару])
        UC10([Аудит журналын қарау])
        UC11([Есеп шығару])
    end
    U --> UC1
    U --> UC2
    U --> UC3
    U --> UC6
    UC2 -.->|include| UC4
    UC2 -.->|extend| UC5
    A --> UC7
    A --> UC8
    A --> UC9
    A --> UC10
    A --> UC11
    U --> UC2
```

## 2. Class диаграммасы

```mermaid
classDiagram
    class AuthController {
      +login(request) ResponseEntity
      +register(request) ResponseEntity
      +verifyMfa(request) ResponseEntity
      +refresh(request) ResponseEntity
    }
    class AuthService {
      +authenticate(username, password) AuthResult
      +register(dto) User
      +verifyMfa(userId, code) boolean
      +refreshToken(token) TokenPair
    }
    class JwtService {
      +generateAccessToken(user) String
      +generateRefreshToken(user) String
      +validate(token) boolean
      +extractClaims(token) Claims
    }
    class MfaService {
      +generateSecret() String
      +verifyCode(secret, code) boolean
    }
    class PasswordEncoderService {
      +encode(raw) String
      +matches(raw, hash) boolean
    }
    class AccessPolicyService {
      +isAllowed(user, resource, action, context) boolean
    }
    class RoleService {
      +createRole(name) Role
      +assignRole(user, role) void
      +getPermissions(user) List~Permission~
    }
    class AbacRuleService {
      +evaluate(rule, context) boolean
    }
    class AuditService {
      +log(event) void
      +findByUser(userId) List~AuditEvent~
    }
    class UserRepository {
      <<interface>>
      +findByUsername(username) Optional~User~
      +save(user) User
    }
    class AuditRepository {
      <<interface>>
      +save(event) void
      +findRecent(limit) List~AuditEvent~
    }
    class User {
      -id Long
      -username String
      -passwordHash String
      -mfaEnabled boolean
      -status UserStatus
      -createdAt Instant
    }
    class Role {
      -id Long
      -name String
    }
    class Permission {
      -id Long
      -code String
    }
    class AbacRule {
      -id Long
      -attribute String
      -operator String
      -value String
      -effect Effect
    }
    class AuditEvent {
      -id Long
      -userId Long
      -eventType EventType
      -ipAddress String
      -occurredAt Instant
      -details String
    }
    class UserStatus {
      <<enumeration>>
      ACTIVE
      BLOCKED
      PENDING_MFA
    }
    class EventType {
      <<enumeration>>
      LOGIN_SUCCESS
      LOGIN_FAILURE
      MFA_FAILURE
      ROLE_CHANGED
      ACCOUNT_BLOCKED
    }
    class Effect {
      <<enumeration>>
      ALLOW
      DENY
    }

    AuthController --> AuthService
    AuthService --> JwtService
    AuthService --> MfaService
    AuthService --> PasswordEncoderService
    AuthService --> UserRepository
    AuthService --> AuditService
    AccessPolicyService --> RoleService
    AccessPolicyService --> AbacRuleService
    RoleService --> UserRepository
    AuditService --> AuditRepository
    User "1" --> "*" Role
    Role "1" --> "*" Permission
    User --> UserStatus
    AuditEvent --> EventType
    AbacRule --> Effect
```
## 3. Database ER диаграммасы

```mermaid
erDiagram
    USERS ||--o{ USER_ROLES : "has"
    ROLES ||--o{ USER_ROLES : "assigned"
    ROLES ||--o{ ROLE_PERMISSIONS : "grants"
    PERMISSIONS ||--o{ ROLE_PERMISSIONS : "included in"
    USERS ||--o| MFA_SECRETS : "owns"
    USERS ||--o{ REFRESH_TOKENS : "holds"
    USERS ||--o{ AUDIT_LOGS : "generates"
    ABAC_RULES }o--o| ROLES : "applies to"

    USERS {
        INTEGER id PK
        TEXT username UK
        TEXT password_hash
        TEXT email
        BOOLEAN mfa_enabled
        TEXT status
        TEXT created_at
    }
    ROLES {
        INTEGER id PK
        TEXT name UK
        TEXT description
    }
    USER_ROLES {
        INTEGER user_id PK, FK
        INTEGER role_id PK, FK
    }
    PERMISSIONS {
        INTEGER id PK
        TEXT code UK
        TEXT description
    }
    ROLE_PERMISSIONS {
        INTEGER role_id PK, FK
        INTEGER permission_id PK, FK
    }
    MFA_SECRETS {
        INTEGER id PK
        INTEGER user_id FK
        TEXT encrypted_secret
        TEXT created_at
    }
    REFRESH_TOKENS {
        INTEGER id PK
        INTEGER user_id FK
        TEXT token_hash UK
        TEXT expires_at
        BOOLEAN revoked
    }
    ABAC_RULES {
        INTEGER id PK
        INTEGER role_id FK
        TEXT attribute
        TEXT operator
        TEXT value
        TEXT effect
    }
    AUDIT_LOGS {
        INTEGER id PK
        INTEGER user_id FK
        TEXT event_type
        TEXT ip_address
        TEXT occurred_at
        TEXT details
    }
```

## 13. Құжаттама

- [Жүйе архитектурасы](docs/ARCHITECTURE.md)
- [API сипаттамасы](docs/API.md)

## 14. Лицензия

-Жоба репозиторийдегі [LICENSE](LICENSE) файлына сәйкес таратылады.
- ## 15. Команда
- №1 Team leader Erasyl
- №2
- №3 Biometric and Cybersecurity (Разработчик биометрического захода - тестировщик) - Bolyssov Darkhan
- №4 
