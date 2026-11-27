
-- V4: Add school ownership to students.

ALTER TABLE students
    ADD COLUMN school_id UUID;

ALTER TABLE students
    ADD CONSTRAINT fk_students_school
        FOREIGN KEY (school_id)
            REFERENCES schools (id)
            ON DELETE RESTRICT;

CREATE INDEX idx_students_school_id
    ON students (school_id);

-- Admission numbers should be unique within a school,
-- rather than globally across all schools.
ALTER TABLE students
DROP CONSTRAINT uk4ijilwehsq4n3vhrdlq722lnc;

CREATE UNIQUE INDEX uk_students_school_admission_number
    ON students (school_id, admission_number);

-- A school must never have more than one SCHOOL_ADMIN.
-- This is enforced by PostgreSQL, including concurrent requests.
CREATE UNIQUE INDEX uk_school_users_one_admin_per_school
    ON school_users (school_id)
    WHERE role = 'SCHOOL_ADMIN';
