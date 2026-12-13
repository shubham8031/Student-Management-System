package com.example.sms.service;

import com.example.sms.dto.PageResponse;
import com.example.sms.dto.StudentRequest;
import com.example.sms.dto.StudentResponse;
import com.example.sms.exception.DuplicateResourceException;
import com.example.sms.exception.ResourceNotFoundException;
import com.example.sms.model.Course;
import com.example.sms.model.Student;
import com.example.sms.repository.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Business logic for students. The controller calls this; this calls the repositories. */
@Service
public class StudentService {

    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;
    private final MarkRepository markRepository;
    private final AttendanceRepository attendanceRepository;
    private final UserRepository userRepository;

    public StudentService(StudentRepository studentRepository, CourseRepository courseRepository,
                          MarkRepository markRepository, AttendanceRepository attendanceRepository,
                          UserRepository userRepository) {
        this.studentRepository = studentRepository;
        this.courseRepository = courseRepository;
        this.markRepository = markRepository;
        this.attendanceRepository = attendanceRepository;
        this.userRepository = userRepository;
    }

    /** Paginated, sortable, searchable list of students. */
    @Transactional(readOnly = true)
    public PageResponse<StudentResponse> getPage(String search, int page, int size, String sortBy, String direction) {
        int safeSize = Math.min(Math.max(size, 1), 100);
        String sortField = switch (sortBy == null ? "" : sortBy) {
            case "name", "email", "year", "id" -> sortBy;   // only allow known fields
            default -> "id";
        };
        Sort sort = "desc".equalsIgnoreCase(direction) ? Sort.by(sortField).descending() : Sort.by(sortField).ascending();
        Pageable pageable = PageRequest.of(Math.max(page, 0), safeSize, sort);

        Page<Student> result = (search == null || search.isBlank())
                ? studentRepository.findAll(pageable)
                : studentRepository.findByNameContainingIgnoreCase(search.trim(), pageable);
        return PageResponse.from(result.map(StudentResponse::from));
    }

    @Transactional(readOnly = true)
    public StudentResponse getById(Long id) {
        return StudentResponse.from(find(id));
    }

    @Transactional
    public StudentResponse create(StudentRequest req) {
        if (studentRepository.existsByEmailIgnoreCase(req.email())) {
            throw new DuplicateResourceException("A student with this email already exists");
        }
        Student student = new Student();
        copy(req, student);
        return StudentResponse.from(studentRepository.save(student));
    }

    @Transactional
    public StudentResponse update(Long id, StudentRequest req) {
        Student student = find(id);
        if (studentRepository.existsByEmailIgnoreCaseAndIdNot(req.email(), id)) {
            throw new DuplicateResourceException("A student with this email already exists");
        }
        copy(req, student);
        return StudentResponse.from(studentRepository.save(student));
    }

    /** Deletes the student and everything that points to the student (marks, attendance, login). */
    @Transactional
    public void delete(Long id) {
        Student student = find(id);
        markRepository.deleteByStudentId(id);
        attendanceRepository.deleteByStudentId(id);
        userRepository.deleteByStudentId(id);
        studentRepository.delete(student);
    }

    @Transactional(readOnly = true)
    public List<StudentResponse> getByCourse(Long courseId) {
        if (!courseRepository.existsById(courseId)) {
            throw new ResourceNotFoundException("Course not found with id " + courseId);
        }
        return studentRepository.findByCourseId(courseId).stream().map(StudentResponse::from).toList();
    }

    private Student find(Long id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with id " + id));
    }

    private void copy(StudentRequest req, Student student) {
        Course course = courseRepository.findById(req.courseId())
                .orElseThrow(() -> new ResourceNotFoundException("Course not found with id " + req.courseId()));
        student.setName(req.name().trim());
        student.setEmail(req.email().trim());
        student.setPhone(req.phone());
        student.setYear(req.year());
        student.setCourse(course);
    }
}
