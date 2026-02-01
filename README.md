# 🎓 Course Management System (CMS)

![Java](https://img.shields.io/badge/Java-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-6DB33F?style=for-the-badge&logo=spring-boot&logoColor=white)
![Spring Security](https://img.shields.io/badge/Spring_Security-6DB33F?style=for-the-badge&logo=spring-security&logoColor=white)
![Thymeleaf](https://img.shields.io/badge/Thymeleaf-005F0F?style=for-the-badge&logo=thymeleaf&logoColor=white)
![Bootstrap](https://img.shields.io/badge/Bootstrap-563D7C?style=for-the-badge&logo=bootstrap&logoColor=white)

## 📖 Introduction

**Course Management System** is a robust web application designed to bridge the gap between instructors and students. It allows educational institutions to manage courses, enrollments, and user roles effectively.

Built with a **Security-first mindset**, this project leverages **Spring Security** for robust authentication and authorization, ensuring data integrity across Admin, Teacher, and Student roles.

## 🌟 Key Features

### 🔐 Security & Architecture
* **Role-Based Access Control (RBAC):** Distinct portals for Admin, Instructors, and Students using `Spring Security`.
* **Secure Authentication:** Custom User Details Service with password encryption (BCrypt).
* **HTTPS/SSL Enabled:** Configured with `keystore.p12` to ensure secure encrypted communication.

### 👨‍💼 Admin & Instructor Modules
* **Course Management:** Create, update, and delete courses, categories, and specializations.
* **Lesson Planning:** Organize curriculum with structured lessons.
* **User Management:** Oversee student enrollments and instructor assignments.

### 👨‍🎓 Student Module
* **Course Discovery:** Browse and search for courses by category or specialization.
* **Enrollment System:** Easy enrollment process with dashboard tracking.
* **Learning Interface:** View lessons and track progress.
* **Reviews:** Ability to leave ratings and reviews for courses.

## 🛠️ Tech Stack

| Layer | Technology |
| :--- | :--- |
| **Backend** | Java 17+, Spring Boot 3.x |
| **Security** | Spring Security, BCrypt, SSL/TLS |
| **Database** | MySQL / H2 Database, Spring Data JPA |
| **Frontend** | Thymeleaf (Server-side rendering), Bootstrap 5, CSS3 |
| **Build Tool** | Maven |

## 🏗️ Database Design (ERD Concept)

The system is built on a relational database model connecting core entities:
* `Users` (Roles: Admin, Teacher, Student)
* `Courses` ↔ `Categories` / `Specializations`
* `Enrollments` (Linking Users to Courses)
* `Lessons` (Content of a course)
* `Reviews`

## 🚀 How to Run

1.  **Clone the repository:**
    ```bash
    git clone [https://github.com/Giabao2110/Course-Management-System.git](https://github.com/Giabao2110/Course-Management-System.git)
    ```
2.  **Configure Database:**
    * Update `src/main/resources/application.properties` with your database credentials (URL, Username, Password).
3.  **Build and Run:**
    ```bash
    mvn spring-boot:run
    ```
4.  **Access the App:**
    * Open browser at: `http://localhost:8080` (or `https://localhost:8443` if SSL is active).

## 👨‍💻 Author

**Le Ngo Gia Bao**
* **Role:** Full-stack Developer & Network Engineer
* **Focus:** Secure Backend Systems & DevOps
* **Email:** giabao21102003@gmail.com

---
*Made with ❤️ and Java.*
