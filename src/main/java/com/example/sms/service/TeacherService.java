package com.example.sms.service;

import com.example.sms.dto.TeacherRequest;
import com.example.sms.exception.DuplicateResourceException;
import com.example.sms.exception.ResourceNotFoundException;
import com.example.sms.model.Teacher;
import com.example.sms.repository.SubjectRepository;
import com.example.sms.repository.TeacherRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TeacherService {

    private final TeacherRepository teacherRepository;
    private final SubjectRepository subjectRepository;

    public TeacherService(TeacherRepository teacherRepository, SubjectRepository subjectRepository) {
        this.teacherRepository = teacherRepository;
        this.subjectRepository = subjectRepository;
    }

    public List<Teacher> getAll() {
        return teacherRepository.findAll();
    }

    public Teacher create(TeacherRequest req) {
        if (teacherRepository.existsByEmailIgnoreCase(req.email())) {
            throw new DuplicateResourceException("A teacher with this email already exists");
        }
        Teacher t = new Teacher();
        t.setName(req.name().trim());
        t.setEmail(req.email().trim());
        t.setDepartment(req.department());
        return teacherRepository.save(t);
    }

    /** Subjects taught by this teacher are kept; they just become "no teacher assigned". */
    @Transactional
    public void delete(Long id) {
        Teacher teacher = teacherRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Teacher not found with id " + id));
        subjectRepository.findByTeacherId(id).forEach(s -> s.setTeacher(null));
        teacherRepository.delete(teacher);
    }
}
