# Employee Management System Portal

A web application for managing company employees. HR staff and administrators sign in, add and update
employee records, organise people into departments, search and filter the directory, and see headcount
and payroll figures on a dashboard.

Built with Spring Boot, Spring Security, Spring Data JPA, Thymeleaf and MySQL.

## Features

- Secure login with two roles, **ADMIN** and **HR** (BCrypt password hashing, CSRF protection)
- Employee records: add, view, edit and delete, with server-side validation
- Auto-generated employee IDs (`EMP` + 6 digits), unique email and Aadhaar checks, minimum age check
- Departments linked to employees; a department with employees cannot be deleted
- Search by name, ID, email or designation, filter by department, paginated list
- Dashboard with total employees, departments, monthly payroll, average salary, headcount per department
  and the most recently added employees
- Aadhaar numbers are shown masked (`XXXX XXXX 1234`) everywhere in the UI
- Print-friendly employee list and detail pages

### Who can do what

| Action | ADMIN | HR |
|---|:---:|:---:|
| View dashboard and employees | yes | yes |
| Add and edit employees | yes | yes |
| Delete employees | yes | no |
| Manage departments | yes | no |

## Architecture

```mermaid
flowchart TB
    Browser["Browser<br/>Thymeleaf pages + Bootstrap"]

    subgraph App["Spring Boot application"]
        Security["Spring Security<br/>form login, BCrypt, roles ADMIN / HR, CSRF"]

        subgraph Web["Web layer (controllers)"]
            Auth["AuthController"]
            Dash["DashboardController"]
            Emp["EmployeeController"]
            Dept["DepartmentController"]
        end

        subgraph Svc["Service layer"]
            ES["EmployeeService"]
            DS["DepartmentService"]
            DBS["DashboardService"]
            UDS["AppUserDetailsService"]
        end

        subgraph Repo["Repository layer (Spring Data JPA)"]
            ER["EmployeeRepository<br/>+ Specifications"]
            DR["DepartmentRepository"]
            UR["AppUserRepository"]
        end
    end

    DB[("MySQL<br/>employees, departments, app_users")]

    Browser -->|HTTP| Security
    Security --> Web
    Web --> Svc
    Svc --> Repo
    Repo -->|Hibernate / JDBC| DB
    UDS -. loads users at login .-> UR
```

**Request flow for adding an employee:** the browser posts the form, Spring Security checks the session and
CSRF token, `EmployeeController` validates the form (Bean Validation), `EmployeeService` applies the business
rules (age, duplicate email / Aadhaar, department exists, unique employee code) and `EmployeeRepository`
saves the record through JPA.

### Data model

```mermaid
erDiagram
    DEPARTMENTS ||--o{ EMPLOYEES : has

    DEPARTMENTS {
        bigint id PK
        varchar name UK
    }

    EMPLOYEES {
        bigint id PK
        varchar emp_code UK
        varchar full_name
        varchar father_name
        date date_of_birth
        decimal salary
        varchar address
        varchar phone
        varchar email UK
        varchar education
        varchar designation
        varchar aadhaar_number UK
        bigint department_id FK
        datetime created_at
    }

    APP_USERS {
        bigint id PK
        varchar username UK
        varchar password
        varchar role
        bit enabled
    }
```

## Tech stack

| Layer | Technology |
|---|---|
| Language / build | Java 17+, Maven (wrapper included) |
| Framework | Spring Boot 3.5 (Web MVC, Data JPA, Validation) |
| Security | Spring Security 6, BCrypt |
| View | Thymeleaf, Thymeleaf Spring Security extras, Bootstrap 5 |
| Database | MySQL 8 (H2 in memory for tests) |
| Testing | JUnit 5, Mockito, Spring Boot Test, Spring Security Test |

## Project structure

```
src/main/java/com/pratik/ems
├── config/          SecurityConfig, DataInitializer (first-run users, departments, sample data)
├── controller/      Auth, Dashboard, Employee, Department controllers
├── service/         Business rules, dashboard figures, UserDetailsService
├── repository/      Spring Data JPA repositories and a headcount projection
├── specification/   Dynamic search filter for the employee list
├── entity/          Employee, Department, AppUser, Role
├── dto/             EmployeeForm (validation rules), DashboardStats
└── exception/       Not-found, field-level and business-rule exceptions
src/main/resources
├── templates/       Thymeleaf pages and shared layout fragments
└── static/css/      Stylesheet
database/schema.sql  Reference MySQL schema
```

## Getting started

### Prerequisites

- JDK 17 or newer
- MySQL 8 running locally (or reachable from your machine)

### 1. Configure the database

The application reads its database settings from environment variables.

| Variable | Default | Purpose |
|---|---|---|
| `DB_PASSWORD` | none, required | MySQL password |
| `DB_USERNAME` | `root` | MySQL user |
| `DB_HOST` | `localhost` | MySQL host |
| `DB_PORT` | `3306` | MySQL port |
| `DB_NAME` | `employee_management` | Database name (created automatically if the user is allowed to) |
| `SERVER_PORT` | `8080` | Web server port |
| `ADMIN_PASSWORD` | `Admin@123` | Password given to the `admin` account on first run |
| `HR_PASSWORD` | `Hr@12345` | Password given to the `hr` account on first run |
| `SEED_SAMPLE_DATA` | `true` | Set to `false` to skip the sample employees |

Git Bash / Linux / macOS:

```bash
export DB_PASSWORD='your-mysql-password'
```

PowerShell:

```powershell
$env:DB_PASSWORD = 'your-mysql-password'
```

In IntelliJ IDEA, add `DB_PASSWORD` under Run, Edit Configurations, Environment variables.

If you prefer to create the tables yourself, run `database/schema.sql` first. Otherwise they are created
on startup.

### 2. Run

```bash
./mvnw spring-boot:run
```

On Windows Command Prompt use `mvnw.cmd spring-boot:run`. Then open <http://localhost:8080>.

### 3. Sign in

On the first start the application creates two accounts and some sample data.

| Role | Username | Password |
|---|---|---|
| Admin | `admin` | `Admin@123` |
| HR | `hr` | `Hr@12345` |

The sample employees are made-up data for demonstration. Set `ADMIN_PASSWORD` and `HR_PASSWORD` before the
first start if you run this anywhere other than your own machine.

## Running the tests

```bash
./mvnw test
```

The tests use an in-memory H2 database, so MySQL is not needed. They cover the service rules, the JPA
search specification and headcount query, entity behaviour, and role-based access to the delete endpoint.

<!--
SCREENSHOTS: save images in docs/ and uncomment.
## Screenshots
![Dashboard](docs/dashboard.png)
![Employee list](docs/employees.png)
-->

## Known limitations and next steps

- No change-password or user-management screen yet; accounts are created on first start
- Aadhaar numbers are masked in the UI but stored as plain text in the database; encryption at rest is the next step
- No audit trail of who changed which record
- No Docker setup yet
- Tests cover the core rules, not full browser flows

## Author

Pratik Kolhe · [GitHub](https://github.com/Pratik-65) · [LinkedIn](https://linkedin.com/in/pratikkolhe66) · pratikkolhe66@gmail.com
