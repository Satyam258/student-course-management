# Student Course Management System

A beginner-to-intermediate **Spring Boot REST API** designed to demonstrate clean backend architecture, CRUD operations, multiple entity relationships, DTOs, validation, exception handling, and service-layer business logic.

The project extends a basic Student CRUD application into a more realistic **Student–Course–Enrollment management system**.

---

## 🚀 Overview

The application manages:

* Students
* Courses
* Student enrollments in courses

The main purpose of this project is not just to implement CRUD operations, but to understand how a real Spring Boot backend separates responsibilities between the:

**Controller → Service → Repository → Database**

The project particularly focuses on understanding the **Service/Business layer**, where application rules and decisions are implemented.

---

## 🛠️ Tech Stack

| Technology              | Purpose                 |
| ----------------------- | ----------------------- |
| Java 17                 | Programming language    |
| Spring Boot 3.3.4       | Backend framework       |
| Spring Web              | REST API development    |
| Spring Data JPA         | Database access         |
| Hibernate               | ORM                     |
| MySQL                   | Relational database     |
| Lombok                  | Boilerplate reduction   |
| Jakarta Bean Validation | Request validation      |
| Maven                   | Dependency management   |
| Postman                 | API testing             |
| IntelliJ IDEA           | Development environment |

---

## 🏗️ Architecture

The application follows a layered architecture:

```text
Client / Postman
       ↓
   Controller
       ↓
     Service
       ↓
   Repository
       ↓
     MySQL
```

### Controller Layer

Responsible for:

* Receiving HTTP requests
* Validating request DTOs
* Calling the appropriate Service
* Returning HTTP responses

Controllers should remain thin and should not contain business logic.

### Service Layer

The main business layer of the application.

Responsible for:

* Business rules
* Entity validation involving multiple objects
* Coordinating multiple repositories
* Managing application operations
* Converting between DTOs and entities where appropriate

Examples of business rules include:

* Only active students can enroll.
* Only active courses can accept enrollments.
* A student cannot have multiple active enrollments for the same course.
* Course capacity cannot be exceeded.

### Repository Layer

Responsible for database access using Spring Data JPA.

Repositories contain operations such as:

* Finding entities
* Checking whether records exist
* Finding records using derived query methods
* Counting active enrollments

Business decisions should remain in the Service layer.

---

## 📦 Project Structure

```text
src/main/java/com/example/studentcourse
│
├── controller
│   ├── StudentController
│   ├── CourseController
│   └── EnrollmentController
│
├── service
│   ├── StudentService
│   ├── CourseService
│   ├── EnrollmentService
│   └── impl
│       ├── StudentServiceImpl
│       ├── CourseServiceImpl
│       └── EnrollmentServiceImpl
│
├── repository
│   ├── StudentRepository
│   ├── CourseRepository
│   └── EnrollmentRepository
│
├── entity
│   ├── Student
│   ├── Course
│   ├── Enrollment
│   └── EnrollmentStatus
│
├── dto
│   ├── student
│   │   ├── StudentRequestDto
│   │   ├── StudentResponseDto
│   │   └── StudentStatusUpdateDto
│   │
│   ├── course
│   │   ├── CourseRequestDto
│   │   └── CourseResponseDto
│   │
│   └── enrollment
│       ├── EnrollmentRequestDto
│       └── EnrollmentResponseDto
│
└── exception
    ├── StudentNotFoundException
    ├── CourseNotFoundException
    ├── EnrollmentNotFoundException
    ├── DuplicateEnrollmentException
    ├── CourseCapacityExceededException
    └── GlobalExceptionHandler
```

---

# 🗃️ Data Model

The application contains three main entities.

## Student

```text
Student
-------
id
name
email
age
department
active
createdAt
```

Student email is unique.

---

## Course

```text
Course
------
id
name
code
description
credits
capacity
active
createdAt
```

Course code is unique.

---

## Enrollment

```text
Enrollment
----------
id
student
course
enrollmentDate
status
```

Enrollment connects a Student with a Course.

Instead of directly creating a `ManyToMany` relationship:

```text
Student ↔ Course
```

the application uses an explicit Enrollment entity:

```text
Student
   │
   │ 1
   │
   ▼
Enrollment
   ▲
   │ 1
   │
Course
```

This allows enrollment-specific information such as:

* Enrollment date
* Enrollment status

to be stored.

---

# 📊 Enrollment Status

Enrollment status is represented using an enum:

```text
ACTIVE
COMPLETED
CANCELLED
```

Typical lifecycle:

```text
ACTIVE
  │
  ├──→ COMPLETED
  │
  └──→ CANCELLED
```

---

# 🔌 API Endpoints

## Student APIs

### Create Student

```http
POST /api/students
```

Example request:

```json
{
  "name": "Satyam Singh",
  "email": "satyam@example.com",
  "age": 23,
  "department": "Computer Science"
}
```

### Get All Students

```http
GET /api/students
```

### Get Student By ID

```http
GET /api/students/{id}
```

### Update Student

```http
PUT /api/students/{id}
```

### Delete Student

```http
DELETE /api/students/{id}
```

### Update Student Status

```http
PATCH /api/students/{id}/status
```

Example:

```json
{
  "active": false
}
```

### Get Active Students

```http
GET /api/students/active
```

### Get Students By Department

```http
GET /api/students/department/{department}
```

---

# 📚 Course APIs

### Create Course

```http
POST /api/courses
```

Example:

```json
{
  "name": "Spring Boot Development",
  "code": "SPRING101",
  "description": "Learning Spring Boot backend development",
  "credits": 4,
  "capacity": 30
}
```

### Get All Courses

```http
GET /api/courses
```

### Get Course By ID

```http
GET /api/courses/{id}
```

### Update Course

```http
PUT /api/courses/{id}
```

### Delete Course

```http
DELETE /api/courses/{id}
```

---

# 🎓 Enrollment APIs

### Create Enrollment

```http
POST /api/enrollments
```

Example:

```json
{
  "studentId": 1,
  "courseId": 1
}
```

### Get All Enrollments

```http
GET /api/enrollments
```

### Get Enrollment By ID

```http
GET /api/enrollments/{id}
```

### Cancel Enrollment

```http
PATCH /api/enrollments/{id}/cancel
```

### Complete Enrollment

```http
PATCH /api/enrollments/{id}/complete
```

### Delete Enrollment

```http
DELETE /api/enrollments/{id}
```

### Get Student Enrollments

```http
GET /api/students/{studentId}/enrollments
```

### Get Course Enrollments

```http
GET /api/courses/{courseId}/enrollments
```

### Get Active Course Enrollments

```http
GET /api/courses/{courseId}/enrollments/active
```

---

# 🧠 Business Rules

The application implements business rules beyond simple CRUD.

### Student Rules

* Student email must be unique.
* Student must exist before it can be used in enrollment operations.
* Student status can be changed between active and inactive.

### Course Rules

* Course code must be unique.
* Course must exist before enrollment.
* Only active courses can accept enrollments.
* Course capacity cannot be exceeded.

### Enrollment Rules

* Only active students can enroll.
* Only active courses can accept enrollments.
* A student cannot have more than one `ACTIVE` enrollment for the same course.
* New enrollments start with `ACTIVE` status.
* `CANCELLED` enrollments do not count toward active course capacity.
* Completed enrollments remain stored in the database.

---

# ⚠️ Exception Handling

The application uses custom exceptions for business and resource errors.

Examples:

```text
StudentNotFoundException
CourseNotFoundException
EnrollmentNotFoundException
DuplicateEnrollmentException
CourseCapacityExceededException
```

A global exception handler using `@RestControllerAdvice` provides consistent API error responses.

Example:

```json
{
  "status": 404,
  "message": "Student with id 10 not found",
  "path": "/api/students/10"
}
```

---

# ✅ Validation

Request DTOs use Jakarta Bean Validation.

Examples include:

```java
@NotBlank
@Email
@NotNull
@Min
@Max
```

Invalid requests are rejected before reaching the business logic.

This creates a clean flow:

```text
HTTP Request
     ↓
DTO Validation
     ↓
Controller
     ↓
Service
     ↓
Repository
```

---

# 🗄️ Database Setup

Create a MySQL database:

```sql
CREATE DATABASE student_course_management;
```

Configure the database connection in:

```text
src/main/resources/application.properties
```

Example:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/student_course_management
spring.datasource.username=root
spring.datasource.password=YOUR_PASSWORD

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true

server.port=8080
```

Replace `YOUR_PASSWORD` with your local MySQL password.

---

# ▶️ Running the Application

### 1. Clone the repository

```bash
git clone <repository-url>
```

### 2. Open the project

Open the project in **IntelliJ IDEA**.

### 3. Configure MySQL

Make sure MySQL is running and the database exists.

### 4. Configure credentials

Update:

```text
application.properties
```

with your MySQL username and password.

### 5. Run the application

Run:

```text
StudentCourseManagementApplication
```

The application starts on:

```text
http://localhost:8080
```

---

# 🧪 Testing

The APIs can be tested using **Postman**.

Recommended testing order:

```text
1. Create Student
       ↓
2. Create Course
       ↓
3. Create Enrollment
       ↓
4. Get Enrollment
       ↓
5. Test duplicate enrollment
       ↓
6. Test course capacity
       ↓
7. Cancel enrollment
       ↓
8. Complete enrollment
       ↓
9. Test inactive student/course
```

Testing business rules is particularly important because the main purpose of this project is understanding the Service layer.

---

# 🎯 Learning Objectives

This project was created to strengthen understanding of:

* Spring Boot REST APIs
* Layered architecture
* Controller vs Service responsibilities
* Business logic implementation
* Spring Data JPA
* Repository query methods
* Entity relationships
* DTOs
* Request validation
* Exception handling
* HTTP status codes
* Transaction management
* REST API design
* Database relationships
* Clean and maintainable backend code

---

# 🔄 Request Flow Example

For an enrollment request:

```text
POST /api/enrollments
        │
        ▼
EnrollmentController
        │
        ▼
EnrollmentService
        │
        ├── Find Student
        │
        ├── Validate Student
        │
        ├── Find Course
        │
        ├── Validate Course
        │
        ├── Check Existing Enrollment
        │
        ├── Check Course Capacity
        │
        ├── Create Enrollment
        │
        ▼
EnrollmentRepository
        │
        ▼
      MySQL
```

The Controller handles the HTTP layer.

The Service handles the business decisions.

The Repository handles database access.

---

# 🚧 Future Improvements

Possible future enhancements include:

* Pagination and sorting
* Search and filtering
* Advanced JPQL queries
* Spring Data Specifications
* Unit tests with JUnit and Mockito
* Integration testing
* OpenAPI / Swagger documentation
* Spring Security
* JWT authentication
* Docker
* Database migrations using Flyway
* Logging and monitoring

These are intentionally outside the current scope so that the core Spring Boot architecture and business layer remain the primary focus.

---

## 👨‍💻 Author

**Satyam Singh**

Backend-focused Java & Spring Boot developer.

This project was built as a practical learning project to move from basic CRUD development toward more structured and business-oriented Spring Boot backend development.
