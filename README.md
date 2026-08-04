# CoachingPro — Backend

Spring Boot REST API for the **CoachingPro Multi-Tenant Coaching Management Platform**.

---

# What is this?

This project is the backend REST API for CoachingPro.
It manages all platform data, including authentication, coaching centers, users, courses, batches, attendance, fees, results, notices, and secure PDF access.

The application follows a **multi-tenant architecture**, allowing thousands of coaching institutes to use the same server while keeping each institute's data completely isolated and secure.

---

# Tech Stack

* Java 17
* Spring Boot 3.x
* Spring Security 6 (JWT Authentication)
* Spring Data JPA + Hibernate
* Flyway (Database Migrations)
* MySQL / MariaDB
* AWS S3 (Private PDF Storage)
* Maven

---

# Local Setup

## 1. Prerequisites

Make sure the following software is installed:

```bash
java -version       # Java 17
mvn -version        # Maven 3.9+
mysql -version      # MySQL 8+ or MariaDB 11+
```

---

## 2. Create Database

Execute the following SQL command:

```sql
CREATE DATABASE coaching_platform
CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;
```

---

## 3. Configure `application.yml`

Open:

```text
src/main/resources/application.yml
```

Configure it as follows:

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/coaching_platform?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=UTC
    username: YOUR_DATABASE_USERNAME
    password: YOUR_DATABASE_PASSWORD

app:
  jwt:
    secret: YOUR_256_BIT_JWT_SECRET
    access-token-expiry: 900000
    refresh-token-expiry: 604800000

  aws:
    access-key: YOUR_AWS_ACCESS_KEY
    secret-key: YOUR_AWS_SECRET_KEY
    region: ap-south-1
    bucket-name: YOUR_S3_BUCKET_NAME
```

---

## 4. Run the Application

```bash
mvn spring-boot:run
```

The backend will start at:

```text
http://localhost:8080
```

On the first startup, Flyway will automatically create all required database tables.

---

### Default Super Admin (Direct work)

Email:    admin@platform.com
Password: Admin@123

---

# Project Structure

```text
backend/
├── src/main/java/com/coachingplatform/backend/
│
├── config/
│   ├── SecurityConfig.java
│   └── S3Config.java
│
├── controller/
│   ├── AuthController.java
│   ├── SuperAdminController.java
│   ├── CoachingAdminController.java
│   ├── TeacherController.java
│   ├── StudentController.java
│   └── PdfController.java
│
├── dto/
│   ├── request/
│   └── response/
│
├── entity/
│   ├── AppUser.java
│   ├── Coaching.java
│   ├── Course.java
│   ├── Batch.java
│   ├── Module.java
│   ├── Pdf.java
│   ├── StudentPdfAccess.java
│   ├── Enrollment.java
│   ├── Attendance.java
│   ├── FeesPayment.java
│   ├── Result.java
│   ├── Notice.java
│   ├── EnrollmentFormat.java
│   ├── EnrollmentCounter.java
│   └── ActivityLog.java
│
├── enums/
│   ├── Role.java
│   ├── CourseStatus.java
│   ├── UnlockType.java
│   ├── PaymentType.java
│   ├── NoticeScope.java
│   └── Gender.java
│
├── exception/
│   ├── GlobalExceptionHandler.java
│   ├── ResourceNotFoundException.java
│   └── ConflictException.java
│
├── repository/
│
├── security/
│   ├── JwtService.java
│   ├── JwtAuthFilter.java
│   └── CustomUserDetailsService.java
│
└── service/
    ├── AuthService.java
    ├── CoachingService.java
    ├── StudentService.java
    ├── TeacherService.java
    ├── CourseService.java
    ├── PdfService.java
    ├── AttendanceService.java
    ├── FeesService.java
    ├── ResultService.java
    ├── NoticeService.java
    ├── ActivityLogService.java
    ├── EnrollmentNumberService.java
    └── StudentDashboardService.java

src/main/resources/
├── db/migration/
├── application.yml
└── application-prod.yml

Dockerfile
pom.xml
README.md
```

---

# Database Tables

| Table              | Description                |
| ------------------ | -------------------------- |
| coaching           | Coaching centers           |
| app_user           | Platform users             |
| enrollment_format  | Enrollment number template |
| enrollment_counter | Enrollment number counter  |
| course             | Courses                    |
| batch              | Course batches             |
| module             | Learning modules           |
| pdf                | Uploaded PDFs              |
| student_pdf_access | Student PDF permissions    |
| enrollment         | Student-to-batch mapping   |
| attendance         | Attendance records         |
| fees_payment       | Fee payment history        |
| result             | Student results            |
| notice             | Announcements              |
| activity_log       | Audit logs                 |

---

# Multi-Tenant Security

Every table contains a `coaching_id` column.
For every authenticated request:

1. Extract the `coaching_id` from the JWT.
2. Execute all database queries using:

```sql
WHERE coaching_id = ?
```

3. Each coaching institute can only access its own data.

---

# PDF Security

* PDFs are stored in a private AWS S3 bucket.
* Direct S3 URLs are never exposed.
* The backend generates a **5-minute pre-signed URL**.
* Student access is verified before generating the URL.
* Download, print, and right-click protection are handled by the frontend.

---

# API Endpoints

## Authentication

```http
POST /api/auth/login
POST /api/auth/change-password
```

---

## Super Admin

```http
GET    /api/super-admin/coachings
POST   /api/super-admin/coachings
PATCH  /api/super-admin/coachings/{id}/activate
PATCH  /api/super-admin/coachings/{id}/deactivate
GET    /api/super-admin/analytics
GET    /api/super-admin/activity-logs
```

---

## Coaching Admin (COACHING_ADMIN + TEACHER for read endpoints)

```http
GET/PUT   /api/coaching-admin/profile
GET/POST  /api/coaching-admin/enrollment-format
GET/POST  /api/coaching-admin/students
DELETE    /api/coaching-admin/students/{id}
POST      /api/coaching-admin/students/{id}/enroll
GET/POST  /api/coaching-admin/teachers
GET/POST  /api/coaching-admin/courses
GET/POST  /api/coaching-admin/batches
DELETE    /api/coaching-admin/batches/{id}
GET/POST  /api/coaching-admin/courses/{id}/modules
PUT       /api/coaching-admin/courses/{id}/modules/reorder
POST      /api/coaching-admin/attendance/mark
GET       /api/coaching-admin/attendance/batch/{id}
GET/POST  /api/coaching-admin/fees/payment
GET       /api/coaching-admin/fees/recent
GET/POST  /api/coaching-admin/results
GET/POST  /api/coaching-admin/notices
POST      /api/coaching-admin/pdfs/{pid}/grant/{sid}
DELETE    /api/coaching-admin/pdfs/{pid}/revoke/{sid}
POST      /api/coaching-admin/pdfs/{pid}/grant-batch/{bid}
```

---

## Teacher

```http
GET  /api/teacher/dashboard
GET  /api/teacher/batches/{id}/students
POST /api/teacher/attendance/mark
POST /api/teacher/results
GET  /api/teacher/notices
```

---

## Student

```http
GET /api/student/dashboard
GET /api/student/roadmap/{courseId}
GET /api/student/attendance/{batchId}
GET /api/student/fees/{courseId}
GET /api/student/results
GET /api/student/notices
```

---

## PDF

```http
POST   /api/pdfs/modules/{id}/upload
GET    /api/pdfs/{id}/view
GET    /api/pdfs/student/{id}/view
DELETE /api/pdfs/{id}
```

---

# Production Environment Variables

```env
DATABASE_URL=jdbc:mysql://YOUR_HOST:3306/coaching_platform
DATABASE_USERNAME=YOUR_DATABASE_USERNAME
DATABASE_PASSWORD=YOUR_DATABASE_PASSWORD

JWT_SECRET=YOUR_256_BIT_JWT_SECRET

AWS_ACCESS_KEY=YOUR_AWS_ACCESS_KEY
AWS_SECRET_KEY=YOUR_AWS_SECRET_KEY
AWS_REGION=ap-south-1
AWS_BUCKET_NAME=YOUR_S3_BUCKET_NAME

SPRING_PROFILES_ACTIVE=prod
```

---

# AWS Deployment

Deployment instructions will be added in a future update.
