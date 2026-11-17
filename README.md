# -IAM-
# Университеттің жеке басты сәйкестендіру және рұқсат басқару платформасы (IAM)

Университет қызметкерлері мен студенттері үшін бір кіру нүктесі арқылы жұмыс істейтін веб-платформа. Жүйе пайдаланушыны сәйкестендіреді, оның рөліне қарай бірегей интерфейс пен қолжетімділікті береді және барлық маңызды әрекеттерді аудит журналында тіркейді.

**Жоба кезеңі:** жобалау және іске асыру  
**Негізгі технологиялар:** Java 17+, Spring Boot, Spring Security, Thymeleaf, PostgreSQL, jjwt  
**Интерфейс:** Веб-нұсқа, әр рөлге арналған бірегей интерфейс және responsive layout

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
- Әр рөлге арналған бірегей dashboard, навигация және функциялар.
- Компьютер, планшет және Android-смартфондарға бейімделу (iPhone қолдауы жоқ).
- Силлабус, тапсырма, жұмыс жіберу және платформаның ішінде тексеру.
- Оқытушының пікір жазуы, бағалау және өзгерістер тарихын сақтау.
- JUnit 5 арқылы тестілеу және GitHub Actions арқылы автоматты тексеру.

## 3. Жоспарланған функциялар

- [ ] Пайдаланушыны тіркеу және кіру (BCrypt құпия сөздері)
- [ ] TOTP арқылы көпфакторлы аутентификация (MFA)
- [ ] JWT access/refresh токендері
- [ ] Рөлдер мен рұқсаттарды басқару (RBAC)
- [ ] Қарапайым ABAC ережелері (уақыт, құрылғы немесе IP бойынша шектеу)
- [ ] Кіру әрекеттерін шектеу (rate limiting)
- [ ] Әкімші панелі
- [ ] Әр рөлге арналған бірегей веб-интерфейс
- [ ] Responsive веб-нұсқа (iPhone қолдауы жоқ)
- [ ] Силлабустарды басқару
- [ ] Тапсырмалар, дедлайндар және файл/мәтін жіберу
- [ ] Тапсырмаларды платформа ішінде тексеру және пікірлер
- [ ] Бағаларды қою және өзгерістер тарихы
- [ ] Аудит журналы және есептер
- [ ] JUnit 5 тестілері (кемінде 20 тест)
- [ ] GitHub Actions CI workflow

> Бұл — жоспарланған функциялар. Тек іске асырылып, тексерілген мүмкіндіктер ғана орындалды деп белгіленеді.

## 4. Рөлдер мен рұқсаттар

Рөлдер міндеттерді бөлу және ең аз артықшылық қағидатымен құрылады. Бір
пайдаланушыға бірнеше рөл берілуі мүмкін, бірақ бір рөл екіншісінің құқықтарын
автоматты түрде қоспайды. Қолжетімділік рөлмен қатар университетке, факультетке,
кафедраға, топқа және нақты бекітілген объектіге байланысты шектеледі.

Әкімші оқу процесін, бағаларды, қаржыны немесе эдвайзерлерді басқармайды.
Оның міндеті — IAM платформасының техникалық конфигурациясы мен пайдаланушы
есептік жазбалары. Қауіпсіздік саясаты, аудит және бизнес-деректерді бақылау
бөлек рөлдерге бөлінген.

| Рөл | Негізгі жауапкершілік | Қатаң шектеу |
|---|---|---|
| Студент | Өз профилі, расписание, қатысуы, силлабус, тапсырма, өз бағалары және оқу ақысы туралы рұқсат етілген мәлімет | Басқа студенттің деректерін, бағаны немесе расписаниені өзгерте алмайды |
| Оқытушы | Өз пәндері мен топтары, силлабус, тапсырма, жұмысты тексеру, баға және қатысу | Тек бекітілген пәні мен тобының бағаларын өзгерте алады |
| Эдвайзер | Бекітілген студенттердің оқу жоспары, прогресі, тіркелуі, академиялық қарызы және кеңестері | Бағаны, қаржыны немесе бекітілмеген студенттерді өзгерте алмайды |
| Диспетчер расписания | Пәндер, оқытушылар, топтар мен аудиториялар бойынша расписание, қақтығыстар және жариялау | Бағаға, студент деректеріне, қаржыға және рөлдерге қол жеткізбейді |
| Регистратор | Студенттерді академиялық тіркеу, топтар, пәнге тіркелу, ауысу және академиялық анықтамалар | Тек академиялық жазбаларды басқарады; бағаға тек берілген рәсімдік құқықпен қол жеткізеді |
| Оқу-әдістемелік қызметкер | Оқу бағдарламалары, оқу жоспарлары, оқу жүктемесі және академиялық есептілік | Жеке бағалар мен қаржыны өзгертпейді |
| Кафедра меңгерушісі | Өз кафедрасының оқытушылары, пәндері, жүктемесі, нәтижелері және кафедралық есептері | Факультеттен тыс деректерге және қаржыға қол жеткізбейді |
| Декан / декан орынбасары | Өз факультетінің студенттері, оқытушылары, топтары, үлгерімі, қатысуы және шешімдерін келісу | Басқа факультеттерге және қаржы деректерін өзгертуге құқығы жоқ |
| Бухгалтер | Өкілетті аумақтағы оқу ақысы, төлемдер, берешек, шарттар және қаржылық құжаттар | Бағаға, расписаниеге, парольдерге және рөлдерге қол жеткізбейді |
| Бас бухгалтер | Бухгалтерлерді бақылау, қаржылық операцияларды келісу, есептер және өзгерістер тарихы | Академиялық деректерді басқармайды |
| Қауіпсіздік әкімшісі | MFA, қауіпсіздік саясаты, күдікті кірулер, блоктау саясаты, ABAC және қауіпсіздік аудиты | Оқу, баға және қаржылық деректерді бизнес-операция ретінде өзгертпейді |
| Аудитор | Рөлдер мен әкімшілік әрекеттердің өзгеру тарихын, аудит және сәйкестік есептерін оқу | Есептерді, рөлдерді, пайдаланушыларды және аудит жазбаларын өзгерте алмайды |
| Жүйелік әкімші | Техникалық есептік жазбалар, интеграциялар, жүйе параметрлері, мониторинг және техникалық журналдар | Бағаға, қаржыға және оқу деректеріне автоматты құқық алмайды |
| Проректор | Өз бағыты бойынша факультеттер мен бөлімдерді бақылау, есептер және шешімдерді келісу | Тек тағайындалған бағыт пен аумақта әрекет етеді |
| Ректор | Университет деңгейіндегі жиынтық көрсеткіштер, факультет есептері және стратегиялық шешімдерді бекіту | Парольдерге, MFA құпияларына және аудитті жасырын өзгертуге қол жеткізбейді |

Әр рөлге жеке dashboard, навигация және рұқсат етілген әрекеттер ғана
көрсетіледі. Кез келген әкімшілік, баға, қаржы және рөл өзгерісі аудит
журналына жазылады; рөлдер иерархия емес, нақты permissions жиынтығы ретінде
беріледі.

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
3. **Академиялық модуль** — расписание, QR-қатысу, силлабус, тапсырма, тексеру және бағалар.
4. **Веб-интерфейс** — әр рөлге арналған dashboard, беттер және responsive layout.
5. **Аудит және есеп** — кіру мен өзгерістерді тіркеу және есептер шығару.

Барлық сұраныстар алдымен аутентификация қабатынан өтеді. Рұқсат тексерісі әр қорғалған ресурста Spring Security арқылы орындалады.

## 7. Жұмыс принципі

1. Пайдаланушы логин мен құпия сөзін енгізеді.
2. Жүйе құпия сөзді BCrypt хэшімен салыстырады.
3. Егер MFA қосылған болса, пайдаланушыдан TOTP коды сұралады.
4. Сәтті аутентификациядан кейін жүйе access және refresh токендерін береді.
5. Әр сұраныста access токен тексеріледі, рөл мен ABAC ережелері қолданылады.
6. Кіру әрекеті, сәтсіз әрекеттер және рөл өзгерістері аудит журналына жазылады.
7. Оқытушы силлабус пен тапсырманы жариялайды, студент жұмысты жібереді, ал оқытушы оны сол платформада тексереді.
8. Әр пайдаланушыға оның рөліне сәйкес жеке веб-интерфейс көрсетіледі.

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
- Тапсырма файлдары типі, өлшемі және мазмұны бойынша тексеріледі.
- Студент басқа студенттің тапсырмасын, бағасын немесе қатысуын өзгерте алмайды.
- Бұл жүйе өндірістік деңгейдегі қауіпсіздік аудитінің орнын басмайды; оқу мақсатындағы шектеулер құжатта көрсетіледі.

## 10. Тестілеу және CI

- Жобада кемінде 20 JUnit 5 тесті жазылады (аутентификация, токендер, рөл тексерісі, ABAC ережелері).
- Әр pull request GitHub Actions арқылы автоматты тексеріледі.
- Тесттер өтпейінше main тармағына қосу мүмкін емес.

## 11. 4 апталық жоспар

### 1-апта: жобалау және базалық каркас

- **Team Leader:** архитектура, API-контракт, RBAC/ABAC және бірегей интерфейс талаптары.
- **Backend Developer:** Spring Boot, PostgreSQL, JPA, миграциялар және негізгі entity.
- **Cybersecurity/QA:** threat model, қауіпсіздік талаптары және тест жоспары.
- **Frontend Developer:** веб-каркас, responsive layout және әр рөлдің dashboard каркасы.

### 2-апта: аутентификация және рөлдер

- **Team Leader:** архитектуралық review және функция көріну ережелерін бекіту.
- **Backend Developer:** BCrypt, JWT, MFA, Spring Security, RBAC/ABAC және аудит.
- **Cybersecurity/QA:** JWT, MFA, rate limiting, блокировка және рөл тесттері.
- **Frontend Developer:** login, register, MFA, profile, access denied және role-based navigation.

### 3-апта: академиялық модуль

- **Барлығы:** алдымен 1–2 аптаның орындалмаған жұмысын жабу. `main` ішінде
  BCrypt, login/register, JWT, MFA/TOTP, RBAC/ABAC, rate limiting, блокировка,
  аудит және API әлі расталмаған.
- **Team Leader:** сервер архитектурасын, API-контракттарды, BCrypt merge және
  Flyway/JPA модельдерін қабылдау; академиялық модуль интеграциясын басқару.
- **Backend Developer:** BCrypt-ті `main`-ге қосу, auth/security/RBAC/ABAC және
  аудитті іске асыру; содан кейін QR-қатысу, бағалар тарихы, силлабус,
  тапсырма, submission және review API.
- **Cybersecurity/QA:** auth, JWT, MFA, рөлдер, миграциялар, QR қайта қолдану,
  файлдар, дедлайндар, бағалар және рұқсаттарға negative/integration tests.
- **Frontend Developer:** нақты API-ға қосылған login/register/MFA/access
  denied; силлабус, тапсырма, жұмыс жіберу, тексеру, баға және QR-ды камерамен
  сканерлеу беттері.

### 4-апта: интеграция және шығару

- **Team Leader:** финалдық review, интеграция, құжаттама және демонстрация.
- **Backend Developer:** әкімшілік API, есептер, іздеу, қателерді өңдеу және API құжаттамасы.
- **Cybersecurity/QA:** regression, integration және security тесттері, кемінде 20 JUnit 5 тесті.
- **Frontend Developer:** барлық бірегей интерфейстер, responsive тексеру және UI қателерін түзету.

## 12. Git жұмыс процесі

- Тармақтар: `main` (тұрақты нұсқа) және `develop` (жұмыс тармағы). Жұмыс `feature/*` тармақтарында жүргізіледі.
- `main` тармағына тек pull request арқылы кіруге болады, оған кемінде бір командалас тексеру (code review) қажет.
- Issues мен Trello карточкалары өзара байланыстырылады.
- Құпия деректер (кілттер, парольдер) репозиторийге түспейді.

## 13. Әзірлеу күйі

Қазіргі кезең — талаптарды талдау, архитектураны жобалау және іске асыруды бастау. Нақты іске асырылу күйі осы README-дегі тапсырмалар арқылы жаңартылады.
## 1. Use Case диаграммасы

```mermaid
flowchart LR
    subgraph ACTORS[Рөлдер]
        ST([Студент])
        TE([Оқытушы])
        AD([Эдвайзер])
        SM([Диспетчер расписания])
        RG([Регистратор])
        DH([Кафедра меңгерушісі])
        DE([Деканат])
        FI([Бухгалтерия])
        AC([Системный администратор])
        SA([Администратор безопасности])
        AU([Аудитор])
        MG([Ректор / проректор])
    end

    subgraph IAM[IAM және қауіпсіздік]
        UC1([Тіркелу және профильді басқару])
        UC2([Жүйеге кіру])
        UC3([MFA кодын баптау және растау])
        UC4([Access және refresh токендерін басқару])
        UC5([Есептік жазбаларды басқару])
        UC6([Рөл мен permission тағайындау])
        UC7([ABAC саясатын басқару])
        UC8([Қауіпсіздік оқиғаларын бақылау])
        UC9([Аудит журналын қарау])
    end

    subgraph ACADEMIC[Академиялық процесс]
        UC10([Студенттерді академиялық тіркеу])
        UC11([Академиялық анықтама беру])
        UC12([Оқу жоспары мен пәнге тіркелуді басқару])
        UC13([Силлабус пен тапсырма жасау])
        UC14([Жұмысты тексеру және баға қою])
        UC15([Баға мен өзгерістер тарихын қарау])
        UC16([QR арқылы қатысуды растау])
        UC17([Эдвайзинг және оқу прогресін бақылау])
        UC18([Кафедралық жүктемені бақылау])
    end

    subgraph SCHEDULE[Расписание]
        UC19([Сабақ және аудитория расписаниесін жасау])
        UC20([Расписание қақтығыстарын тексеру])
        UC21([Расписаниені жариялау және өзгеріс тарихы])
    end

    subgraph FINANCE[Қаржы және бақылау]
        UC22([Төлемдер мен оқу ақысы туралы деректерді жүргізу])
        UC23([Қаржылық операцияны келісу])
        UC24([Университеттік есептерді қалыптастыру])
        UC25([Факультет пен бөлімдерді бақылау])
    end

    ST --> UC1
    ST --> UC2
    ST --> UC3
    ST --> UC15
    ST --> UC16
    ST --> UC17
    TE --> UC2
    TE --> UC13
    TE --> UC14
    TE --> UC16
    AD --> UC17
    RG --> UC10
    RG --> UC11
    RG --> UC12
    DH --> UC18
    DH --> UC15
    DE --> UC15
    DE --> UC25
    SM --> UC19
    SM --> UC20
    SM --> UC21
    FI --> UC22
    FI --> UC24
    MG --> UC23
    MG --> UC24
    MG --> UC25
    AC --> UC4
    AC --> UC5
    SA --> UC6
    SA --> UC7
    SA --> UC8
    AU --> UC9
    AU --> UC24
    UC2 -.->|include| UC3
    UC2 -.->|include| UC4
    UC14 -.->|include| UC15
    UC19 -.->|include| UC20
    UC23 -.->|include| UC9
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
    class AcademicService {
      +createSyllabus(dto) Syllabus
      +createAssignment(dto) Assignment
      +submitAssignment(dto) Submission
      +reviewSubmission(dto) Review
      +recordAttendance(qrToken) AttendanceRecord
      +setGrade(dto) Grade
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
    AcademicService --> AccessPolicyService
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
    COURSES ||--o{ SYLLABI : "has"
    SYLLABI ||--o{ ASSIGNMENTS : "contains"
    ASSIGNMENTS ||--o{ ASSIGNMENT_SUBMISSIONS : "receives"
    ASSIGNMENT_SUBMISSIONS ||--o{ ASSIGNMENT_REVIEWS : "has"
    COURSES ||--o{ LESSONS : "has"
    LESSONS ||--o{ ATTENDANCE_QR_SESSIONS : "opens"
    LESSONS ||--o{ ATTENDANCE_RECORDS : "records"
    USERS ||--o{ GRADES : "receives"
    GRADES ||--o{ GRADE_CHANGE_HISTORY : "has"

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
    SYLLABI {
        INTEGER id PK
        INTEGER course_id FK
        INTEGER teacher_id FK
        TEXT title
        TEXT status
    }
    ASSIGNMENTS {
        INTEGER id PK
        INTEGER syllabus_id FK
        TEXT title
        TEXT due_at
        INTEGER max_score
    }
    ASSIGNMENT_SUBMISSIONS {
        INTEGER id PK
        INTEGER assignment_id FK
        INTEGER student_id FK
        TEXT content
        TEXT submitted_at
        TEXT status
    }
    ASSIGNMENT_REVIEWS {
        INTEGER id PK
        INTEGER submission_id FK
        INTEGER reviewer_id FK
        INTEGER score
        TEXT comment
        TEXT status
    }
    LESSONS {
        INTEGER id PK
        INTEGER course_id FK
        INTEGER group_id FK
        INTEGER teacher_id FK
        TEXT starts_at
        TEXT ends_at
    }
    ATTENDANCE_QR_SESSIONS {
        INTEGER id PK
        INTEGER lesson_id FK
        TEXT qr_token_hash
        TEXT expires_at
        BOOLEAN revoked
    }
    ATTENDANCE_RECORDS {
        INTEGER id PK
        INTEGER lesson_id FK
        INTEGER student_id FK
        TEXT confirmed_at
        TEXT status
    }
    GRADES {
        INTEGER id PK
        INTEGER course_id FK
        INTEGER student_id FK
        INTEGER teacher_id FK
        INTEGER value
        TEXT updated_at
    }
    GRADE_CHANGE_HISTORY {
        INTEGER id PK
        INTEGER grade_id FK
        INTEGER changed_by FK
        INTEGER old_value
        INTEGER new_value
        TEXT reason
        TEXT changed_at
    }
```

## 13. Құжаттама

- [Жүйе архитектурасы](docs/ARCHITECTURE.md)
- [API сипаттамасы](docs/API.md)

## 14. Лицензия

-Жоба репозиторийдегі [LICENSE](LICENSE) файлына сәйкес таратылады.
- ## 15. Команда
- №1 Team leader Erasyl
- №2 Developer Zhandos
- №3 Biometric and Cybersecurity (Разработчик биометрического захода - тестировщик) - Darkhan
- №4 
