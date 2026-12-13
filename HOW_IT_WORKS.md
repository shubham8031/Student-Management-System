# How this project works (read this before the interview)

## 1. The layers
```
Browser (index.html + JavaScript)
   |  HTTP + JSON
Controller   receives the request, checks the role (@PreAuthorize)
   |
Service      business rules (duplicate email, marks <= max marks, same course check)
   |
Repository   talks to MySQL (Spring Data JPA)
   |
Database     tables
```
Why layers? Each class has one job, so code is easier to read, test and change.

## 2. Login with JWT (the most asked topic)
1. Browser sends `POST /api/auth/login` with username and password.
2. `AuthService.login` calls `AuthenticationManager.authenticate(...)`.
   Spring loads the user through `CustomUserDetailsService` and compares the password with the stored **BCrypt hash**.
3. If correct, `JwtService.generateToken` creates a **JWT**: a signed string containing the username, the role and an expiry time.
4. The browser keeps the token and sends it with every request: `Authorization: Bearer <token>`.
5. `JwtAuthFilter` runs before every request. It verifies the signature and expiry with the secret key,
   loads the user and marks the request as logged in.
6. `SecurityConfig` says which URLs are public (`/api/auth/login`, the page, Swagger) and that all others need login.
7. `@PreAuthorize("hasRole('ADMIN')")` on a controller method blocks students with 403.
8. No token or a bad token gives 401.

Why JWT? The server does not store sessions (stateless). The token itself proves who you are, and nobody can change it without the secret key.

Why BCrypt? Passwords are never saved as plain text. BCrypt is a slow one-way hash, so stolen hashes are hard to crack.

## 3. A student can only see their own data
`CurrentUser.checkAccess(studentId)`: an admin passes, a student passes only if the id equals the `studentId` stored in their login.
Otherwise `AccessDeniedException` becomes a 403 response.

## 4. Relations (JPA)
- Many students belong to one course (`@ManyToOne` in `Student`).
- A subject belongs to one course and optionally one teacher.
- `Mark` links a student and a subject, with a unique rule: one mark row per student per subject.
- `Attendance` links a student and a subject for one date.

## 5. Business rules in the service layer
- Email must be unique for students and teachers.
- Marks obtained cannot be more than maximum marks.
- A subject must belong to the student's own course (marks and attendance).
- Deleting a student also deletes their marks, attendance and login (otherwise the foreign keys would block it).
- Deleting a teacher keeps the subjects, they just have no teacher.

## 6. Pagination and sorting
`StudentService.getPage` builds a `PageRequest` with a `Sort`. Only known fields (`id`, `name`, `email`, `year`)
are allowed for sorting, so nobody can send a wrong field name. The page size is limited to 100.

## 7. Reports (custom JPQL queries)
- Toppers: JOIN marks, students and courses, GROUP BY student, ORDER BY percentage.
- Subject average: AVG over marks GROUP BY subject.
- Low attendance: GROUP BY student with HAVING percentage below 75.
The same ideas as plain SQL are in `database/schema.sql`.

## 8. Error handling
`GlobalExceptionHandler` converts exceptions to JSON with the right status code:
400 (validation), 401 (bad login), 403 (not allowed), 404 (not found), 409 (duplicate).

## 9. Tests
- `GradeCalculatorTest`: plain unit test.
- `JwtServiceTest`: valid, tampered and expired tokens.
- `StudentServiceTest`, `MarkServiceTest`: Mockito mocks the repositories, so tests run without a database.

## 10. Questions you may be asked
- What is the difference between `@Controller` and `@RestController`?
- What does `@Autowired` / constructor injection do? (Here constructor injection is used.)
- What is the difference between `@Entity` and a DTO? Why use DTOs?
- What is `@Transactional`?
- What are `@OneToMany`, `@ManyToOne`? What is a foreign key?
- What is the difference between `WHERE` and `HAVING`? `INNER JOIN` and `LEFT JOIN`?
- Why is the password hashed? Why is JWT stateless?
- How would you deploy this? (Docker, environment variables for secrets.)
