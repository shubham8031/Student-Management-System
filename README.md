# Student Management System (v2)

A full-stack web app to manage students, courses, teachers, subjects, marks and attendance, with **login and roles**.
Built with **Java 17, Spring Boot 3, Spring Security (JWT), Spring Data JPA, MySQL** and a plain HTML/CSS/JavaScript frontend.

> Learning project by **<YOUR NAME>** (IEM Kolkata).

## Features
**Security**
- Login with JWT tokens, passwords stored as BCrypt hashes
- Two roles: **ADMIN** (manages everything) and **STUDENT** (sees only their own marks and attendance)

**Admin**
- Students: add, edit, delete, search by name, sort, pagination, create a student login
- Courses, teachers and subjects (a subject belongs to a course and can have a teacher)
- Marks: add/update marks per subject, automatic percentage and grade
- Attendance: mark a whole class in one go, per-subject and overall percentage, low attendance list (below 75%)
- Reports: top 5 students, average per subject

**Quality**
- Validation (email, phone, year, marks range) with clean error messages
- Global exception handling (404, 409 duplicate, 400, 401, 403)
- Unit tests with JUnit 5 and Mockito
- Swagger UI with an Authorize button for the JWT token
- Dockerfile and Docker Compose

## Tech stack
| Part | Technology |
|------|------------|
| Language | Java 17 |
| Framework | Spring Boot 3.2 (Web, Data JPA, Validation, Security) |
| Auth | JWT (jjwt) + BCrypt |
| Database | MySQL |
| Tests | JUnit 5, Mockito |
| API docs | springdoc-openapi |
| Frontend | HTML, CSS, JavaScript (`src/main/resources/static/index.html`) |

## Database tables
`courses`, `students`, `teachers`, `subjects`, `marks`, `attendance`, `users`
(relations: student → course, subject → course, subject → teacher, marks → student + subject, attendance → student + subject).
See `database/schema.sql` for the tables and 9 practice queries (JOIN, GROUP BY, HAVING, subquery).

## Project structure
```
src/main/java/com/example/sms
  config/       security setup, Swagger setup, first admin + sample courses
  security/     JWT creation, JWT filter, "who is logged in" helper
  controller/   REST endpoints
  service/      business logic
  repository/   database access (Spring Data JPA + custom queries)
  model/        entities = tables
  dto/          request/response objects
  exception/    global error handling
  util/         grade calculator
src/test/java   unit tests
```

## Run on your laptop
1. Install **JDK 17**, **Maven** and **MySQL**. Start MySQL.
2. Set environment variables (do not write passwords in code):
   - Windows PowerShell:
     ```
     $env:DB_PASSWORD="your_mysql_password"
     $env:ADMIN_PASSWORD="choose_admin_password"
     ```
   - Linux / Mac: `export DB_PASSWORD=... ADMIN_PASSWORD=...`
3. Run: `mvn spring-boot:run`
4. Open http://localhost:8080 and log in as **admin** with your `ADMIN_PASSWORD`
   (if you did not set it, the default is `admin123`, so change it before sharing).
5. Run the tests: `mvn test`

### First steps in the app
1. **Courses & subjects:** a few courses already exist. Add subjects for a course.
2. **Students:** add a few students. Use **Create login** on a student.
3. **Marks** and **Attendance** tabs: enter data.
4. Log out and log in as the student to see the student view.
5. **Reports** tab shows toppers and averages.

## Run with Docker Compose (app + MySQL together)
```
cp .env.example .env      # then edit the values
docker compose up --build
```
Open http://localhost:8080.

## API
Open http://localhost:8080/swagger-ui/index.html, call `POST /api/auth/login`, copy the token, click **Authorize** and paste it.

| Method | URL | Who |
|--------|-----|-----|
| POST | `/api/auth/login` | everyone |
| POST | `/api/auth/users` | admin (create a student login) |
| GET | `/api/students?search=&page=0&size=10&sortBy=name&direction=asc` | admin |
| GET | `/api/students/me` , `/api/students/{id}` | student (own only) / admin |
| POST / PUT / DELETE | `/api/students` , `/api/students/{id}` | admin |
| GET / POST | `/api/courses` | all / admin |
| GET | `/api/courses/{id}/students` , `/api/courses/stats` | admin |
| GET / POST / DELETE | `/api/teachers` | all / admin / admin |
| GET / POST | `/api/subjects?courseId=` | all / admin |
| POST | `/api/marks` | admin |
| GET | `/api/marks/me` , `/api/marks/student/{id}` | student (own only) / admin |
| DELETE | `/api/marks/{id}` | admin |
| POST | `/api/attendance` , `/api/attendance/bulk` | admin |
| GET | `/api/attendance/me` , `/api/attendance/student/{id}` | student (own only) / admin |
| GET | `/api/attendance/low` | admin |
| GET | `/api/reports/toppers` , `/api/reports/subject-averages` | admin |

## Deploy online (optional)
Create a MySQL database on a cloud service, then deploy this repo (it has a `Dockerfile`) on a platform like Render or Railway.
Set `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `JWT_SECRET` and `ADMIN_PASSWORD` as environment variables.

## Screenshots
Add screenshots here after running the app: `![Students](screenshots/students.png)`

## Ideas to extend
- Refresh tokens and a "change password" page
- Export marks as PDF or CSV
- Semester-wise marks
- Integration tests with Testcontainers
