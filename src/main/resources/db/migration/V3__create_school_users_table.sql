-- V3: Enforce school contact details and create school users

-- 1. Make school contact email and phone compulsory.

ALTER TABLE schools
    ALTER COLUMN contact_email SET NOT NULL,
ALTER
COLUMN phone_number SET NOT NULL;

ALTER TABLE schools
    ADD CONSTRAINT chk_schools_contact_email_not_blank
        CHECK (BTRIM(contact_email) <> ''),
    ADD CONSTRAINT chk_schools_phone_number_not_blank
        CHECK (BTRIM(phone_number) <> '');

-- 2. Create school users table.

CREATE TABLE school_users
(
    id            UUID         NOT NULL,
    school_id     UUID         NOT NULL,
    full_name     VARCHAR(150) NOT NULL,
    email         VARCHAR(254) NOT NULL,
    phone_number  VARCHAR(30),
    password_hash VARCHAR(255) NOT NULL,
    role          VARCHAR(30)  NOT NULL,
    status        VARCHAR(30)  NOT NULL,
    created_at    TIMESTAMP WITHOUT TIME ZONE NOT NULL,

    CONSTRAINT pk_school_users
        PRIMARY KEY (id),

    CONSTRAINT fk_school_users_school
        FOREIGN KEY (school_id)
            REFERENCES schools (id)
            ON DELETE RESTRICT,

    CONSTRAINT chk_school_users_role
        CHECK (role IN (
                        'SCHOOL_ADMIN',
                        'TEACHER',
                        'ACCOUNTANT',
                        'REGISTRAR'
            )),

    CONSTRAINT chk_school_users_status
        CHECK (status IN (
                          'ACTIVE',
                          'DISABLED',
                          'PENDING_ACTIVATION'
            )),

    CONSTRAINT chk_school_users_full_name_not_blank
        CHECK (BTRIM(full_name) <> ''),

    CONSTRAINT chk_school_users_email_not_blank
        CHECK (BTRIM(email) <> '')
);

-- 3. Ensure emails are unique, ignoring letter case.

CREATE UNIQUE INDEX uk_school_users_email_lower
    ON school_users (LOWER(email));

-- 4. Speed up queries that retrieve users belonging to a school.

CREATE INDEX idx_school_users_school_id
    ON school_users (school_id);
