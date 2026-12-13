package com.example.sms.controller;

import com.example.sms.dto.CourseRequest;
import com.example.sms.dto.CourseStat;
import com.example.sms.dto.StudentResponse;
import com.example.sms.model.Course;
import com.example.sms.service.CourseService;
import com.example.sms.service.StudentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/courses")
public class CourseController {

    private final CourseService courseService;
    private final StudentService studentService;

    public CourseController(CourseService courseService, StudentService studentService) {
        this.courseService = courseService;
        this.studentService = studentService;
    }

    @GetMapping
    public List<Course> getAll() {
        return courseService.getAll();
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    public Course create(@Valid @RequestBody CourseRequest request) {
        return courseService.create(request);
    }

    @GetMapping("/{id}/students")
    @PreAuthorize("hasRole('ADMIN')")
    public List<StudentResponse> studentsOfCourse(@PathVariable Long id) {
        return studentService.getByCourse(id);
    }

    @GetMapping("/stats")
    @PreAuthorize("hasRole('ADMIN')")
    public List<CourseStat> stats() {
        return courseService.stats();
    }
}
