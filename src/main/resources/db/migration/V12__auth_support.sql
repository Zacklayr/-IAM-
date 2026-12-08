ALTER TABLE users ADD COLUMN mfa_secret VARCHAR(255);

INSERT INTO roles (name, description)
VALUES
    ('ROLE_STUDENT', 'Студент'),
    ('ROLE_TEACHER', 'Преподаватель'),
    ('ROLE_RECTOR', 'Ректор'),
    ('ROLE_VICE_RECTOR', 'Проректор'),
    ('ROLE_DEAN', 'Декан'),
    ('ROLE_DEPUTY_DEAN', 'Заместитель декана'),
    ('ROLE_DEPARTMENT_HEAD', 'Заведующий кафедрой'),
    ('ROLE_ADVISOR', 'Эдвайзер'),
    ('ROLE_SCHEDULE_MANAGER', 'Диспетчер расписания'),
    ('ROLE_REGISTRAR', 'Регистратор'),
    ('ROLE_ACADEMIC_OFFICER', 'Учебный отдел'),
    ('ROLE_ACCOUNTANT', 'Бухгалтер'),
    ('ROLE_CHIEF_ACCOUNTANT', 'Главный бухгалтер'),
    ('ROLE_SYSTEM_ADMIN', 'Системный администратор'),
    ('ROLE_SECURITY_ADMIN', 'Администратор безопасности'),
    ('ROLE_AUDITOR', 'Аудитор')
ON CONFLICT (name) DO NOTHING;
