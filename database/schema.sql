-- Optional: the app creates these tables by itself (Hibernate ddl-auto=update).
-- Use this file to understand the tables, or to practise SQL.

CREATE DATABASE IF NOT EXISTS student_db;
USE student_db;

CREATE TABLE IF NOT EXISTS courses (
    id   BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS students (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    name       VARCHAR(255) NOT NULL,
    email      VARCHAR(255) NOT NULL UNIQUE,
    phone      VARCHAR(255),
    study_year INT NOT NULL,
    course_id  BIGINT NOT NULL,
    FOREIGN KEY (course_id) REFERENCES courses(id)
);

CREATE TABLE IF NOT EXISTS teachers (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    name       VARCHAR(255) NOT NULL,
    email      VARCHAR(255) NOT NULL UNIQUE,
    department VARCHAR(255)
);

CREATE TABLE IF NOT EXISTS subjects (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    name       VARCHAR(255) NOT NULL,
    code       VARCHAR(255) NOT NULL UNIQUE,
    course_id  BIGINT NOT NULL,
    teacher_id BIGINT,
    FOREIGN KEY (course_id)  REFERENCES courses(id),
    FOREIGN KEY (teacher_id) REFERENCES teachers(id)
);

CREATE TABLE IF NOT EXISTS marks (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id      BIGINT NOT NULL,
    subject_id      BIGINT NOT NULL,
    marks_obtained  INT NOT NULL,
    max_marks       INT NOT NULL,
    UNIQUE (student_id, subject_id),
    FOREIGN KEY (student_id) REFERENCES students(id),
    FOREIGN KEY (subject_id) REFERENCES subjects(id)
);

CREATE TABLE IF NOT EXISTS attendance (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id      BIGINT NOT NULL,
    subject_id      BIGINT NOT NULL,
    attendance_date DATE NOT NULL,
    present         BOOLEAN NOT NULL,
    UNIQUE (student_id, subject_id, attendance_date),
    FOREIGN KEY (student_id) REFERENCES students(id),
    FOREIGN KEY (subject_id) REFERENCES subjects(id)
);

CREATE TABLE IF NOT EXISTS users (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    username   VARCHAR(255) NOT NULL UNIQUE,
    password   VARCHAR(255) NOT NULL,          -- BCrypt hash
    role       VARCHAR(20)  NOT NULL,          -- ADMIN or STUDENT
    student_id BIGINT
);

-- =====================  Practice queries  =====================

-- 1. Students with course (JOIN)
SELECT s.id, s.name, c.name AS course
FROM students s JOIN courses c ON s.course_id = c.id;

-- 2. Student count per course, including courses with 0 students (LEFT JOIN + GROUP BY)
SELECT c.name, COUNT(s.id) AS student_count
FROM courses c LEFT JOIN students s ON s.course_id = c.id
GROUP BY c.id, c.name;

-- 3. Subjects with course and teacher (3-table JOIN, teacher can be empty)
SELECT sub.code, sub.name AS subject, c.name AS course, t.name AS teacher
FROM subjects sub
JOIN courses c ON sub.course_id = c.id
LEFT JOIN teachers t ON sub.teacher_id = t.id;

-- 4. Marks of every student with percentage (4-table JOIN)
SELECT st.name AS student, sub.name AS subject, m.marks_obtained, m.max_marks,
       ROUND(m.marks_obtained * 100.0 / m.max_marks, 2) AS percentage
FROM marks m
JOIN students st  ON m.student_id = st.id
JOIN subjects sub ON m.subject_id = sub.id;

-- 5. Toppers: best overall percentage first
SELECT st.name, c.name AS course,
       SUM(m.marks_obtained) AS total, SUM(m.max_marks) AS out_of,
       ROUND(SUM(m.marks_obtained) * 100.0 / SUM(m.max_marks), 2) AS percentage
FROM marks m
JOIN students st ON m.student_id = st.id
JOIN courses c   ON st.course_id = c.id
GROUP BY st.id, st.name, c.name
ORDER BY percentage DESC
LIMIT 5;

-- 6. Average percentage per subject
SELECT sub.name, ROUND(AVG(m.marks_obtained * 100.0 / m.max_marks), 2) AS avg_percentage
FROM marks m JOIN subjects sub ON m.subject_id = sub.id
GROUP BY sub.id, sub.name;

-- 7. Students with overall attendance below 75% (GROUP BY + HAVING)
SELECT st.name,
       COUNT(*) AS classes,
       SUM(a.present) AS attended,
       ROUND(SUM(a.present) * 100.0 / COUNT(*), 2) AS percentage
FROM attendance a JOIN students st ON a.student_id = st.id
GROUP BY st.id, st.name
HAVING SUM(a.present) * 100.0 / COUNT(*) < 75;

-- 8. Subjects where the average is above 70% (HAVING on marks)
SELECT sub.name, ROUND(AVG(m.marks_obtained * 100.0 / m.max_marks), 2) AS avg_percentage
FROM marks m JOIN subjects sub ON m.subject_id = sub.id
GROUP BY sub.id, sub.name
HAVING AVG(m.marks_obtained * 100.0 / m.max_marks) > 70;

-- 9. Students who have no marks yet (subquery / NOT EXISTS)
SELECT st.name FROM students st
WHERE NOT EXISTS (SELECT 1 FROM marks m WHERE m.student_id = st.id);
