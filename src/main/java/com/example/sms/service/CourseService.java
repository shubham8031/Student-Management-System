package com.example.sms.service;

import com.example.sms.dto.CourseRequest;
import com.example.sms.dto.CourseStat;
import com.example.sms.exception.DuplicateResourceException;
import com.example.sms.model.Course;
import com.example.sms.repository.CourseRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CourseService {

    private final CourseRepository courseRepository;

    public CourseService(CourseRepository courseRepository) {
        this.courseRepository = courseRepository;
    }

    public List<Course> getAll() {
        return courseRepository.findAll();
    }

    public Course create(CourseRequest req) {
        String name = req.name().trim();
        if (courseRepository.existsByNameIgnoreCase(name)) {
            throw new DuplicateResourceException("This course already exists");
        }
        return courseRepository.save(new Course(name));
    }

    public List<CourseStat> stats() {
        return courseRepository.countStudentsPerCourse();
    }
}
