-- V2: Create schools table

CREATE TABLE schools
(
    id            UUID         NOT NULL,
    name          VARCHAR(150) NOT NULL,
    contact_email VARCHAR(150),
    phone_number  VARCHAR(30),
    address       VARCHAR(255),
    status        VARCHAR(20)  NOT NULL,
    created_at    TIMESTAMP WITHOUT TIME ZONE NOT NULL,

    CONSTRAINT pk_schools PRIMARY KEY (id),

    CONSTRAINT chk_schools_status
        CHECK (status IN ('ACTIVE', 'INACTIVE'))
);
