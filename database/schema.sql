-- Reference schema for the Employee Management System.
-- The application creates and updates these tables by itself (spring.jpa.hibernate.ddl-auto=update),
-- so running this file is optional. Use it if you prefer to prepare the database manually.

CREATE DATABASE IF NOT EXISTS employee_management
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE employee_management;

CREATE TABLE IF NOT EXISTS app_users (
    id        BIGINT       NOT NULL AUTO_INCREMENT,
    username  VARCHAR(50)  NOT NULL,
    password  VARCHAR(100) NOT NULL,   -- BCrypt hash
    role      VARCHAR(20)  NOT NULL,   -- ADMIN or HR
    enabled   BIT          NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_app_users_username (username)
);

CREATE TABLE IF NOT EXISTS departments (
    id    BIGINT      NOT NULL AUTO_INCREMENT,
    name  VARCHAR(80) NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_departments_name (name)
);

CREATE TABLE IF NOT EXISTS employees (
    id              BIGINT         NOT NULL AUTO_INCREMENT,
    emp_code        VARCHAR(12)    NOT NULL,
    full_name       VARCHAR(100)   NOT NULL,
    father_name     VARCHAR(100)   NOT NULL,
    date_of_birth   DATE           NOT NULL,
    salary          DECIMAL(12, 2) NOT NULL,
    address         VARCHAR(255)   NOT NULL,
    phone           VARCHAR(15)    NOT NULL,
    email           VARCHAR(120)   NOT NULL,
    education       VARCHAR(30)    NOT NULL,
    designation     VARCHAR(80)    NOT NULL,
    aadhaar_number  VARCHAR(12)    NOT NULL,
    department_id   BIGINT         NOT NULL,
    created_at      DATETIME(6)    NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_employees_emp_code (emp_code),
    UNIQUE KEY uk_employees_email (email),
    UNIQUE KEY uk_employees_aadhaar (aadhaar_number),
    KEY idx_employees_department (department_id),
    CONSTRAINT fk_employees_department FOREIGN KEY (department_id) REFERENCES departments (id)
);
