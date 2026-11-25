CREATE TABLE student_groups (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE,
    faculty_id BIGINT NOT NULL,
    department_id BIGINT,
    created_at TIMESTAMP WITH TIME ZONE
        NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_student_groups_faculty
        FOREIGN KEY (faculty_id)
        REFERENCES faculties(id),

    CONSTRAINT fk_student_groups_department
        FOREIGN KEY (department_id)
        REFERENCES departments(id)
);

CREATE INDEX idx_student_groups_faculty
ON student_groups(faculty_id);

CREATE INDEX idx_student_groups_department
ON student_groups(department_id);