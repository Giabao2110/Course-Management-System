# 📚 MangaHub - Multi-Protocol Netcentric System

> **Course Project:** Netcentric Programming  
> **Role:** System Architect & Lead Developer

## 📖 Introduction
MangaHub is not just a manga reading website; it is a comprehensive simulation of a **Netcentric System** that acts as a "Telecommunications Hub". The backend is engineered to handle **5 concurrent network protocols** (HTTP, TCP, UDP, WebSocket, gRPC) within a single architecture, addressing real-world challenges in data synchronization, real-time communication, and reliable broadcasting.

## 🚀 Key Technical Features

The system demonstrates advanced networking concepts by deploying distinct protocols for specific use cases:

### 1. HTTP REST API (Port 8080)
* **Purpose:** Standard user interactions and resource management.
* **Features:**
    * User Authentication (Registration, Login) using **JWT (JSON Web Tokens)**.
    * Library Management: CRUD operations for manga titles and chapters.
    * Served via **Gin-Gonic** framework for high performance.

### 2. WebSocket (Real-Time Communication)
* **Purpose:** Full-duplex communication channel for interactive features.
* **Features:**
    * **Live Chat System:** Enables instant messaging between connected users.
    * **Real-time Notifications:** Pushes updates (e.g., "New Chapter Released") instantly to the frontend without polling.

### 3. TCP Protocol (Port 9090 - Reliable Sync)
* **Purpose:** Simulates critical data synchronization from IoT or mobile devices.
* **Mechanism:** Establishes a persistent, reliable connection to ensure reading progress is synced accurately across devices with zero data loss.

### 4. UDP Protocol (Port 9091 - Fast Broadcasting)
* **Purpose:** A "Public Address System" for high-speed, non-critical alerts.
* **Mechanism:** Broadcasts system-wide events (e.g., Server Maintenance alerts) to all active clients with minimal latency.

### 5. Internal Service (Mock gRPC)
* **Purpose:** Models microservices communication for complex internal data queries.

## 🛠️ Technology Stack

* **Language:** Go (Golang) - Chosen for its superior concurrency handling (Goroutines).
* **Web Framework:** Gin-Gonic.
* **Protocols:** Gorilla WebSocket, Native `net` package for TCP/UDP.
* **Database:** SQLite (Embedded, Zero-configuration) / GORM.
* **Security:** Bcrypt (Password Hashing), JWT (Stateless Auth).
* **Frontend:** HTML5, CSS3 (Glassmorphism UI), JavaScript (ES6+).

## ⚙️ Installation & Setup

**Prerequisites:**
* Go 1.20+
* GCC Compiler (for SQLite drivers)

**Steps:**
1.  **Clone the repository:**
    ```bash
    git clone [https://github.com/giabao2110/MangaHub.git](https://github.com/giabao2110/MangaHub.git)
    cd MangaHub
    ```

2.  **Install dependencies:**
    ```bash
    go mod tidy
    ```

3.  **Run the Super Server:**
    ```bash
    go run cmd/api-server/main.go
    ```
    *The server will initialize the database and start listening on all defined ports.*

4.  **Access the Application:**
    * Web Interface: `http://localhost:8080`
    * Default Admin Credentials: `admin` / `123456`

## 📂 Project Structure
```bash
MangaHub/
├── cmd/
│   └── api-server/    # Entry point (Starts HTTP, TCP, UDP, WS concurrently)
├── pkg/
│   └── database/      # SQLite connection & Migration logic
├── internal/
│   ├── auth/          # JWT Middleware & Handlers
│   ├── tcp/           # TCP Server implementation
│   └── udp/           # UDP Server implementation
└── web/               # Frontend Assets
---

### 2. Project: Course Management System (Security Focus)
*Tập trung vào RBAC (Phân quyền) và Bảo mật hệ thống - Rất tốt cho vị trí Tech Risk.*

```markdown
# 🎓 Course Management System (CMS)

> **Focus:** Web Security, Role-Based Access Control (RBAC), and Data Integrity.

## 📖 Overview
A robust web-based platform built with **Java Spring Boot** designed to streamline academic workflows. This project emphasizes **System Security** by implementing strict authorization mechanisms to separate administrative privileges from student access, ensuring data confidentiality and integrity.

## 🔐 Security & Risk Management Features

### 1. Role-Based Access Control (RBAC)
* Implemented utilizing **Spring Security** to enforce strict access policies.
* **Admin Zone (`/admin/**`):** Full privileges to manage courses, instructors, and student data. Protected against unauthorized access.
* **Student Zone (`/student/**`):** Restricted access limited to personal enrollment data and course viewing.
* **Automatic Redirection:** Custom `SuccessHandler` routes users to their specific dashboard based on their granted authorities upon login.

### 2. Secure Authentication Flow
* Utilizes `DaoAuthenticationProvider` backed by a custom `UserDetailsService`.
* Session management ensures secure user contexts throughout the application lifecycle.

### 3. Data Integrity & Validation
* **Normalized Database Schema:** Designed in **SQL Server** to minimize redundancy and ensure consistency across complex relationships (Users ↔ Enrollments ↔ Courses).
* **Input Validation:** Applied at both Controller and Service layers to prevent common vulnerabilities.

## 🛠️ Technology Stack

* **Backend:** Java 17, Spring Boot 3.0 (Spring Security, Spring Data JPA).
* **Frontend:** Thymeleaf (Server-side rendering), Bootstrap 5.
* **Database:** SQL Server / MySQL.
* **Build Tool:** Maven.

## 🚀 Key Functionalities

### For Administrators
* **Course Lifecycle Management:** Create, Update, Delete courses and categorize them by specialization.
* **Content Management:** Upload video lessons and assign them to specific modules.
* **User Oversight:** View and manage student enrollments and instructor profiles.

### For Students
* **Enrollment System:** Browse catalogs and enroll in courses.
* **Learning Interface:** Access video lectures and track progress.
* **Review System:** Submit ratings and feedback for completed courses.

## ⚙️ How to Run

1.  **Clone the repository:**
    ```bash
    git clone [https://github.com/giabao2110/course-management-system.git](https://github.com/giabao2110/course-management-system.git)
    ```

2.  **Configure Database:**
    * Update `src/main/resources/application.properties` with your SQL Server credentials.

3.  **Build and Run:**
    ```bash
    mvn spring-boot:run
    ```

4.  **Access:**
    * Homepage: `http://localhost:8080`
    * Admin Dashboard: `http://localhost:8080/admin`
