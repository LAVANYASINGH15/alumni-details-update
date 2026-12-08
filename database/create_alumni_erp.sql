-- =====================================================================
-- create_alumni_erp.sql
-- Academic-ERP : Alumni Details Update (8.3)
-- Creates the database and the tables. Foreign keys, extra constraints
-- are added in alter_alumni_erp.sql; sample data is in insert_alumni_erp.sql.
-- Run order: create -> alter -> insert.   Target: MySQL 8.0.16+
-- =====================================================================

CREATE DATABASE IF NOT EXISTS alumni_erp
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE alumni_erp;

-- Minimal slice of the Academic-ERP Students table (only what Alumni needs)
CREATE TABLE students (
    student_id   BIGINT       NOT NULL AUTO_INCREMENT,
    roll_number  VARCHAR(50)  NOT NULL,
    first_name   VARCHAR(100) NOT NULL,
    last_name    VARCHAR(100) NULL,
    email        VARCHAR(150) NOT NULL,
    CONSTRAINT pk_students PRIMARY KEY (student_id),
    CONSTRAINT uq_students_roll_number UNIQUE (roll_number),
    CONSTRAINT uq_students_email UNIQUE (email)
) ENGINE = InnoDB;

-- Master list of organisations (Academic-ERP: Organisations)
CREATE TABLE organisations (
    id       BIGINT       NOT NULL AUTO_INCREMENT,
    name     VARCHAR(150) NOT NULL,
    address  VARCHAR(255) NULL,
    CONSTRAINT pk_organisations PRIMARY KEY (id),
    CONSTRAINT uq_organisations_name UNIQUE (name)
) ENGINE = InnoDB;

-- Academic-ERP: Alumni (1:1 with students)
CREATE TABLE alumni (
    id              BIGINT       NOT NULL AUTO_INCREMENT,
    email           VARCHAR(150) NOT NULL,
    contact_number  VARCHAR(20)  NULL,
    student_id      BIGINT       NOT NULL,
    CONSTRAINT pk_alumni PRIMARY KEY (id),
    CONSTRAINT uq_alumni_email UNIQUE (email),
    CONSTRAINT uq_alumni_student UNIQUE (student_id)
) ENGINE = InnoDB;

-- Academic-ERP: Alumni_Education (many per alumnus)
CREATE TABLE alumni_education (
    id            BIGINT       NOT NULL AUTO_INCREMENT,
    alumni_id     BIGINT       NOT NULL,
    degree        VARCHAR(100) NOT NULL,
    passing_year  INT          NOT NULL,
    joining_year  INT          NOT NULL,
    college_name  VARCHAR(150) NOT NULL,
    address       VARCHAR(255) NULL,
    CONSTRAINT pk_alumni_education PRIMARY KEY (id)
) ENGINE = InnoDB;

-- Academic-ERP: Alumni_Organisation (junction: alumnus <-> organisation, with job details)
-- leaving_date NULL means the alumnus is currently working there.
-- (ERD column "position" is stored as position_title to avoid the SQL keyword.)
CREATE TABLE alumni_organisation (
    id               BIGINT       NOT NULL AUTO_INCREMENT,
    organisation_id  BIGINT       NOT NULL,
    alumni_id        BIGINT       NOT NULL,
    position_title   VARCHAR(100) NOT NULL,
    joining_date     DATE         NOT NULL,
    leaving_date     DATE         NULL,
    CONSTRAINT pk_alumni_organisation PRIMARY KEY (id)
) ENGINE = InnoDB;

-- Login accounts and RBAC role (Google email -> ADMIN | ALUMNI)
CREATE TABLE app_user (
    id         BIGINT       NOT NULL AUTO_INCREMENT,
    email      VARCHAR(150) NOT NULL,
    user_role  VARCHAR(20)  NOT NULL,
    CONSTRAINT pk_app_user PRIMARY KEY (id),
    CONSTRAINT uq_app_user_email UNIQUE (email),
    CONSTRAINT ck_app_user_role CHECK (user_role IN ('ADMIN', 'ALUMNI'))
) ENGINE = InnoDB;
