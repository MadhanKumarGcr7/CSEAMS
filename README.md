# 🏆 College Sports & Extracurricular Activities Management System (CSEAMS)

> A full-stack web application for managing college sports events, extracurricular activities, student participation, points/rankings, and achievement certificates — built with **Spring Boot 3.2**, **MySQL**, and **Thymeleaf**.

---

## 📋 Table of Contents
- [Features](#-features)
- [Tech Stack](#-tech-stack)
- [Architecture](#-architecture)
- [Prerequisites](#-prerequisites)
- [Getting Started](#-getting-started)
- [Database Setup](#-database-setup)
- [Default Accounts](#-default-accounts)
- [Project Structure](#-project-structure)
- [API Reference](#-api-reference)
- [Running Tests](#-running-tests)
- [Screenshots](#-screenshots)

---

## ✨ Features

### 👨‍💼 Admin
- Dashboard with real-time analytics (event counts, student metrics, department breakdown)
- Manage students, staff, departments, and clubs
- Bulk student import via CSV upload
- Announcement broadcasting (to all / students / staff)
- System-wide reporting — export data as PDF or CSV

### 👩‍🏫 Staff (Event Coordinator)
- Create, edit, and manage events (sports / cultural / club activities)
- Approve or reject student participation requests
- Submit event outcomes (results, attendance, medals)
- View department-specific event calendars

### 🎓 Student
- Browse and register for upcoming events
- Track participation history with points earned
- Live leaderboard rankings (overall + department)
- Download PDF achievement certificates
- View announcements and notifications

### 🔐 Security
- JWT-based stateless authentication
- Role-based access control (Admin / Staff / Student)
- Account lockout after 5 failed login attempts
- Password reset via email token

---

## 🛠️ Tech Stack

| Layer      | Technology                      |
|------------|---------------------------------|
| Backend    | Java 17, Spring Boot 3.2        |
| Security   | Spring Security 6, JWT (JJWT)   |
| Database   | MySQL 8.x, Spring Data JPA      |
| Frontend   | Thymeleaf, HTML5, CSS3, JS (ES6)|
| PDF Gen    | iText 7                         |
| CSV        | OpenCSV                         |
| Build      | Maven 3.9+                      |
| Tests      | JUnit 5, Mockito                |

---

## 🏗️ Architecture

```
CSEAMS/
├── Controller Layer     → REST + Thymeleaf view routing
├── Service Layer        → Business logic, transactions
├── Repository Layer     → Spring Data JPA (CRUD + custom queries)
├── Model Layer          → 13 JPA Entities (3NF normalised DB)
├── Security Layer       → JWT filter, RBAC, BCrypt encoding
└── Frontend             → Thymeleaf templates + vanilla CSS/JS
```

---

## 📦 Prerequisites

- **Java 17** (JDK 17+)
- **Maven 3.9+**
- **MySQL 8.x** running locally
- (Optional) **Git** for cloning

---

## 🚀 Getting Started

### 1. Clone the Repository

```bash
git clone https://github.com/your-org/cseams.git
cd cseams
```

### 2. Configure Database

Open `src/main/resources/application.properties` and verify:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/cseams?createDatabaseIfNotExist=true
spring.datasource.username=root
spring.datasource.password=dbms
```

Adjust `username` and `password` to match your MySQL installation.

### 3. Initialise the Database

```bash
mysql -u root -p < src/main/resources/db/schema.sql
mysql -u root -p < src/main/resources/db/seed.sql
```

### 4. Build and Run

```bash
mvn clean install -DskipTests
mvn spring-boot:run
```

The application will start at → **http://localhost:8080**

---

## 🗄️ Database Setup

The `schema.sql` creates 13 tables:

| Table               | Purpose                           |
|---------------------|-----------------------------------|
| `users`             | Authentication, roles             |
| `departments`       | Department master data            |
| `clubs`             | Club/society master data          |
| `students`          | Student profiles linked to users  |
| `staff`             | Staff profiles linked to users    |
| `events`            | Event master records              |
| `event_schedules`   | Scheduling, venue slots           |
| `registrations`     | Student event registrations       |
| `attendance`        | Event day attendance tracking     |
| `results`           | Event outcomes (positions)        |
| `achievements`      | Medals/certificates               |
| `points`            | Points ledger per student         |
| `rankings`          | Computed rankings (overall + dept)|
| `notifications`     | System announcements              |
| `audit_logs`        | Security/action audit trail       |

---

## 🔑 Default Accounts

After running `seed.sql`, the following accounts are available:

| Role    | Email                  | Password      |
|---------|------------------------|---------------|
| Admin   | admin@college.edu      | Admin@123     |
| Staff   | staff@college.edu      | Staff@123     |
| Student | student@college.edu    | Student@123   |

> ⚠️ **Change these passwords immediately in any non-development environment.**

---

## 📁 Project Structure

```
src/
├── main/
│   ├── java/com/cseams/
│   │   ├── config/           # App configuration
│   │   ├── controller/       # MVC & REST controllers
│   │   ├── dto/              # Request/Response DTOs
│   │   ├── exception/        # Custom exceptions & handlers
│   │   ├── model/            # JPA entities
│   │   ├── repository/       # Spring Data JPA repos
│   │   ├── security/         # JWT, filters, RBAC
│   │   └── service/          # Business logic services
│   └── resources/
│       ├── db/               # schema.sql, seed.sql
│       ├── static/
│       │   ├── css/          # main.css
│       │   └── js/           # main.js, dashboard.js, events.js, rankings.js
│       ├── templates/        # Thymeleaf HTML templates
│       └── application.properties
└── test/
    └── java/com/cseams/service/
        ├── AuthServiceTest.java
        ├── PointsServiceTest.java
        └── RankingServiceTest.java
```

---

## 🔌 API Reference

### Auth
| Method | Endpoint                     | Description            |
|--------|------------------------------|------------------------|
| POST   | `/api/auth/login`            | Authenticate and get JWT |
| POST   | `/api/auth/forgot-password`  | Request reset email    |
| POST   | `/api/auth/reset-password`   | Submit new password    |

### Events
| Method | Endpoint                          | Description                  |
|--------|-----------------------------------|------------------------------|
| GET    | `/api/events`                     | List all events               |
| POST   | `/api/events`                     | Create event (Staff/Admin)    |
| PUT    | `/api/events/{id}`                | Update event                  |
| POST   | `/api/events/{id}/register`       | Student registration          |
| PUT    | `/api/events/{id}/cancel`         | Cancel event                  |

### Students
| Method | Endpoint                            | Description               |
|--------|-------------------------------------|---------------------------|
| GET    | `/api/students`                     | List students (Admin)     |
| GET    | `/api/students/{id}`                | Get student profile       |
| PUT    | `/api/students/{id}`                | Update profile            |
| POST   | `/api/admin/students/import`        | Bulk CSV import           |

### Rankings
| Method | Endpoint              | Description           |
|--------|-----------------------|-----------------------|
| GET    | `/api/rankings`       | Global leaderboard    |

---

## 🧪 Running Tests

```bash
# Run all unit tests
mvn test

# Run tests with coverage report
mvn test jacoco:report
```

Coverage reports are generated at `target/site/jacoco/index.html`.

---

## 📸 Screenshots

> Screenshots can be added here after running the application.

---

## 📄 License

This project is developed as an academic capstone project for the Department of Computer Science & Engineering.  
All rights reserved © 2025.

---

*Built with ❤️ using Spring Boot & Thymeleaf*
