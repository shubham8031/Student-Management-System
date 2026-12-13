package com.example.sms.repository;

import com.example.sms.dto.CourseStat;
import com.example.sms.model.Course;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface CourseRepository extends JpaRepository<Course, Long> {

    boolean existsByNameIgnoreCase(String name);

    // SQL: SELECT c.name, COUNT(s.id) FROM courses c LEFT JOIN students s ON s.course_id = c.id GROUP BY c.id, c.name
    @Query("SELECT new com.example.sms.dto.CourseStat(c.name, COUNT(s)) "
         + "FROM Course c LEFT JOIN Student s ON s.course.id = c.id "
         + "GROUP BY c.id, c.name ORDER BY c.name")
    List<CourseStat> countStudentsPerCourse();
}
