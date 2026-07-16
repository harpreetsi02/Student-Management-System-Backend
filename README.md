# CoachingPro — Backend

Spring Boot REST API for CoachingPro Multi-Tenant Coaching Management Platform.

## What is this?

Ye ek REST API hai jo coaching platform ka sara data manage karti hai.
Multi-tenant architecture hai — matlab ek hi server pe hazaaron
coaching centers ka data bilkul alag alag rakha jata hai.

## Tech Stack

- Java 17
- Spring Boot 3.x
- Spring Security 6 (JWT)
- Spring Data JPA + Hibernate
- Flyway (database migrations)
- MySQL / MariaDB
- AWS S3 (PDF storage)
- Maven

## Local Setup

### Step 1 — Prerequisites check karo

java -version       # Java 17 hona chahiye
mvn -version        # Maven 3.9+ hona chahiye
mysql -version      # MySQL 8+ ya MariaDB 11+

### Step 2 — Database banao

MySQL mein ye run karo:

CREATE DATABASE coaching_platform
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

### Step 3 — application.yml configure karo

src/main/resources/application.yml kholo aur fill karo:

spring:
  datasource:
    url: jdbc:mysql://localhost:3306/coaching_platform?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=UTC
    username: root
    password: APNA_MYSQL_PASSWORD

app:
  jwt:
    secret: "3cfa76ef14937c1c0ea519f8fc057a80fcd04a7420f8e8bcd0a7567c272e007b"
    access-token-expiry: 900000
    refresh-token-expiry: 604800000
  aws:
    access-key: AWS_ACCESS_KEY
    secret-key: AWS_SECRET_KEY
    region: ap-south-1
    bucket-name: BUCKET_NAME

### Step 4 — Run karo

mvn spring-boot:run

Backend start hoga: http://localhost:8080

Pehli baar run karne pe Flyway automatically saari tables bana dega.

### Default Super Admin (seedha kaam karta hai)

Email:    admin@platform.com
Password: Admin@123

## Project Structure

backend/
├── src/main/java/com/coachingplatform/backend/
│   ├── config/
│   │   ├── SecurityConfig.java      # JWT + CORS + role permissions
│   │   └── S3Config.java            # AWS S3 setup
│   │
│   ├── controller/
│   │   ├── AuthController.java      # /api/auth/*
│   │   ├── SuperAdminController.java
│   │   ├── CoachingAdminController.java
│   │   ├── TeacherController.java
│   │   ├── StudentController.java
│   │   └── PdfController.java
│   │
│   ├── dto/
│   │   ├── request/                 # Jo data frontend bhejta hai
│   │   └── response/                # Jo data frontend ko milta hai
│   │
│   ├── entity/                      # Database tables
│   │   ├── AppUser.java             # Saare users (4 roles)
│   │   ├── Coaching.java            # Coaching centers
│   │   ├── Course.java
│   │   ├── Batch.java
│   │   ├── Module.java
│   │   ├── Pdf.java
│   │   ├── StudentPdfAccess.java    # Per-student PDF unlock
│   │   ├── Enrollment.java          # Student-Batch mapping
│   │   ├── Attendance.java
│   │   ├── FeesPayment.java
│   │   ├── Result.java
│   │   ├── Notice.java
│   │   ├── EnrollmentFormat.java
│   │   ├── EnrollmentCounter.java
│   │   └── ActivityLog.java
│   │
│   ├── enums/
│   │   ├── Role.java                # SUPER_ADMIN, COACHING_ADMIN, TEACHER, STUDENT
│   │   ├── CourseStatus.java        # ACTIVE, INACTIVE, COMPLETED
│   │   ├── UnlockType.java          # MANUAL, DATE, ATTENDANCE, FEES
│   │   ├── PaymentType.java         # REGISTRATION, MONTHLY, FULL, PARTIAL
│   │   ├── NoticeScope.java         # GENERAL, COURSE, BATCH
│   │   └── Gender.java
│   │
│   ├── exception/
│   │   ├── GlobalExceptionHandler.java
│   │   ├── ResourceNotFoundException.java
│   │   └── ConflictException.java
│   │
│   ├── repository/                  # JPA repositories
│   │
│   ├── security/
│   │   ├── JwtService.java          # Token banana aur validate karna
│   │   ├── JwtAuthFilter.java       # Har request pe token check
│   │   └── CustomUserDetailsService.java
│   │
│   └── service/                     # Business logic
│       ├── AuthService.java
│       ├── CoachingService.java
│       ├── StudentService.java
│       ├── TeacherService.java
│       ├── CourseService.java
│       ├── PdfService.java
│       ├── AttendanceService.java
│       ├── FeesService.java
│       ├── ResultService.java
│       ├── NoticeService.java
│       ├── ActivityLogService.java
│       ├── EnrollmentNumberService.java
│       └── StudentDashboardService.java
│
├── src/main/resources/
│   ├── db/migration/               # V1 se V17 tak SQL files
│   ├── application.yml             # Local config
│   └── application-prod.yml        # Production config (env vars use karta hai)
│
├── Dockerfile
├── pom.xml
└── README.md

## Database Tables

| Table | Description |
|-------|-------------|
| coaching | Coaching centers |
| app_user | Saare users — students, teachers, admins |
| enrollment_format | Custom enrollment number template per coaching |
| enrollment_counter | Auto-increment counter per coaching |
| course | Courses per coaching |
| batch | Batches per course |
| module | Learning modules per course |
| pdf | PDFs per module |
| student_pdf_access | Per-student PDF access control |
| enrollment | Student-to-batch mapping |
| attendance | Daily attendance records |
| fees_payment | Fee payment history |
| result | Test results |
| notice | Announcements |
| activity_log | Audit trail |

## Multi-Tenant Security

Har table mein coaching_id column hai.
Jab bhi koi API call aati hai:
1. JWT se coaching_id nikalo
2. Saari queries WHERE coaching_id = ? ke sath hoti hain
3. Ek coaching doosri coaching ka data kabhi nahi dekh sakti

## PDF Security

- PDFs AWS S3 private bucket mein store hoti hain
- Koi bhi direct URL se PDF access nahi kar sakta
- Backend 5-minute ka pre-signed URL generate karta hai
- Student ke liye pehle access check hota hai, tab URL milta hai
- Download, print, right-click sab frontend pe disable hai

## API List

### Auth
POST /api/auth/login
POST /api/auth/change-password

### Super Admin
GET    /api/super-admin/coachings
POST   /api/super-admin/coachings
PATCH  /api/super-admin/coachings/{id}/activate
PATCH  /api/super-admin/coachings/{id}/deactivate
GET    /api/super-admin/analytics
GET    /api/super-admin/activity-logs

### Coaching Admin (COACHING_ADMIN + TEACHER for read endpoints)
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

### Teacher
GET  /api/teacher/dashboard
GET  /api/teacher/batches/{id}/students
POST /api/teacher/attendance/mark
POST /api/teacher/results
GET  /api/teacher/notices

### Student
GET /api/student/dashboard
GET /api/student/roadmap/{courseId}
GET /api/student/attendance/{batchId}
GET /api/student/fees/{courseId}
GET /api/student/results
GET /api/student/notices

### PDFs
POST   /api/pdfs/modules/{id}/upload
GET    /api/pdfs/{id}/view
GET    /api/pdfs/student/{id}/view
DELETE /api/pdfs/{id}

## Environment Variables (Production)

| Variable | Description |
|----------|-------------|
| DATABASE_URL | jdbc:mysql://host:3306/coaching_platform |
| DATABASE_USERNAME | Database username |
| DATABASE_PASSWORD | Database password |
| JWT_SECRET | 256-bit random secret |
| AWS_ACCESS_KEY | AWS IAM user access key |
| AWS_SECRET_KEY | AWS IAM user secret key |
| AWS_REGION | ap-south-1 |
| AWS_BUCKET_NAME | S3 bucket name |
| SPRING_PROFILES_ACTIVE | prod |

## AWS Deployment

Step by step guide ke liye neeche padho.