package com.example.sms.service;

import com.example.sms.dto.SubjectRequest;
import com.example.sms.dto.SubjectResponse;
import com.example.sms.exception.DuplicateResourceException;
import com.example.sms.exception.ResourceNotFoundException;
import com.example.sms.model.Subject;
import com.example.sms.model.Teacher;
import com.example.sms.repository.CourseRepository;
import com.example.sms.repository.SubjectRepository;
import com.example.sms.repository.TeacherRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class SubjectService {

    private final SubjectRepository subjectRepository;
    private final CourseRepository courseRepository;
    private final TeacherRepository teacherRepository;

    public SubjectService(SubjectRepository subjectRepository, CourseRepository courseRepository,
                          TeacherRepository teacherRepository) {
        this.subjectRepository = subjectRepository;
        this.courseRepository = courseRepository;
        this.teacherRepository = teacherRepository;
    }

    @Transactional(readOnly = true)
    public List<SubjectResponse> getAll(Long courseId) {
        List<Subject> subjects = courseId == null ? subjectRepository.findAll() : subjectRepository.findByCourseId(courseId);
        return subjects.stream().map(SubjectResponse::from).toList();
    }

    @Transactional
    public SubjectResponse create(SubjectRequest req) {
        if (subjectRepository.existsByCodeIgnoreCase(req.code().trim())) {
            throw new DuplicateResourceException("A subject with this code already exists");
        }
        Subject subject = new Subject();
        subject.setName(req.name().trim());
        subject.setCode(req.code().trim().toUpperCase());
        subject.setCourse(courseRepository.findById(req.courseId())
                .orElseThrow(() -> new ResourceNotFoundException("Course not found with id " + req.courseId())));
        if (req.teacherId() != null) {
            Teacher teacher = teacherRepository.findById(req.teacherId())
                    .orElseThrow(() -> new ResourceNotFoundException("Teacher not found with id " + req.teacherId()));
            subject.setTeacher(teacher);
        }
        return SubjectResponse.from(subjectRepository.save(subject));
    }
}
