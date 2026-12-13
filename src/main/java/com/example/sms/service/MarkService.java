package com.example.sms.service;

import com.example.sms.dto.MarkReport;
import com.example.sms.dto.MarkRequest;
import com.example.sms.dto.MarkResponse;
import com.example.sms.exception.ResourceNotFoundException;
import com.example.sms.model.Mark;
import com.example.sms.model.Student;
import com.example.sms.model.Subject;
import com.example.sms.repository.MarkRepository;
import com.example.sms.repository.StudentRepository;
import com.example.sms.repository.SubjectRepository;
import com.example.sms.util.GradeCalculator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class MarkService {

    private static final int DEFAULT_MAX_MARKS = 100;

    private final MarkRepository markRepository;
    private final StudentRepository studentRepository;
    private final SubjectRepository subjectRepository;

    public MarkService(MarkRepository markRepository, StudentRepository studentRepository,
                       SubjectRepository subjectRepository) {
        this.markRepository = markRepository;
        this.studentRepository = studentRepository;
        this.subjectRepository = subjectRepository;
    }

    /** Adds marks, or updates them if this student already has marks for this subject. */
    @Transactional
    public MarkResponse save(MarkRequest req) {
        int max = req.maxMarks() == null ? DEFAULT_MAX_MARKS : req.maxMarks();
        if (req.marksObtained() > max) {
            throw new IllegalArgumentException("Marks obtained cannot be more than maximum marks");
        }
        Student student = studentRepository.findById(req.studentId())
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with id " + req.studentId()));
        Subject subject = subjectRepository.findById(req.subjectId())
                .orElseThrow(() -> new ResourceNotFoundException("Subject not found with id " + req.subjectId()));
        if (!subject.getCourse().getId().equals(student.getCourse().getId())) {
            throw new IllegalArgumentException("This subject does not belong to the student's course");
        }

        Mark mark = markRepository.findByStudentIdAndSubjectId(student.getId(), subject.getId())
                .orElseGet(Mark::new);
        mark.setStudent(student);
        mark.setSubject(subject);
        mark.setMarksObtained(req.marksObtained());
        mark.setMaxMarks(max);
        return toResponse(markRepository.save(mark));
    }

    @Transactional(readOnly = true)
    public MarkReport reportFor(Long studentId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with id " + studentId));
        List<Mark> marks = markRepository.findByStudentId(studentId);

        long obtained = marks.stream().mapToLong(Mark::getMarksObtained).sum();
        long max = marks.stream().mapToLong(Mark::getMaxMarks).sum();
        double percentage = GradeCalculator.percentage(obtained, max);
        String grade = marks.isEmpty() ? "-" : GradeCalculator.grade(percentage);

        return new MarkReport(student.getId(), student.getName(),
                marks.stream().map(this::toResponse).toList(), obtained, max, percentage, grade);
    }

    @Transactional
    public void delete(Long id) {
        if (!markRepository.existsById(id)) {
            throw new ResourceNotFoundException("Mark not found with id " + id);
        }
        markRepository.deleteById(id);
    }

    private MarkResponse toResponse(Mark m) {
        double pct = GradeCalculator.percentage(m.getMarksObtained(), m.getMaxMarks());
        return new MarkResponse(m.getId(), m.getSubject().getName(), m.getSubject().getCode(),
                m.getMarksObtained(), m.getMaxMarks(), pct, GradeCalculator.grade(pct));
    }
}
