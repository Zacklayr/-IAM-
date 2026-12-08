CREATE TABLE courses (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(150) NOT NULL,
    code VARCHAR(50) NOT NULL UNIQUE,
    description VARCHAR(1000),
    credits INTEGER NOT NULL,
    department_id BIGINT NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE
        NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT chk_courses_credits
        CHECK (credits > 0),

    CONSTRAINT fk_courses_department
        FOREIGN KEY (department_id)
        REFERENCES departments(id)
);

CREATE INDEX idx_courses_department_id
ON courses(department_id);

CREATE INDEX idx_courses_name
ON courses(name);