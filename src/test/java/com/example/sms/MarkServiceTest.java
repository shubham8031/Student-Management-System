package com.example.sms;

import com.example.sms.dto.MarkRequest;
import com.example.sms.dto.MarkResponse;
import com.example.sms.model.Course;
import com.example.sms.model.Mark;
import com.example.sms.model.Student;
import com.example.sms.model.Subject;
import com.example.sms.repository.MarkRepository;
import com.example.sms.repository.StudentRepository;
import com.example.sms.repository.SubjectRepository;
import com.example.sms.service.MarkService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MarkServiceTest {

    @Mock MarkRepository markRepository;
    @Mock StudentRepository studentRepository;
    @Mock SubjectRepository subjectRepository;
    @InjectMocks MarkService service;

    private Course course(long id) {
        Course c = new Course("Course " + id);
        c.setId(id);
        return c;
    }

    private Student student(long id, Course course) {
        Student s = new Student();
        s.setId(id);
        s.setName("Student " + id);
        s.setCourse(course);
        return s;
    }

    private Subject subject(long id, Course course) {
        Subject s = new Subject();
        s.setId(id);
        s.setName("Java");
        s.setCode("JAVA101");
        s.setCourse(course);
        return s;
    }

    @Test
    void rejectsMarksAboveMaximum() {
        MarkRequest req = new MarkRequest(1L, 1L, 120, 100);
        assertThrows(IllegalArgumentException.class, () -> service.save(req));
    }

    @Test
    void rejectsSubjectFromAnotherCourse() {
        when(studentRepository.findById(1L)).thenReturn(Optional.of(student(1L, course(1L))));
        when(subjectRepository.findById(1L)).thenReturn(Optional.of(subject(1L, course(2L))));

        assertThrows(IllegalArgumentException.class, () -> service.save(new MarkRequest(1L, 1L, 80, 100)));
    }

    @Test
    void savesNewMarkWithPercentageAndGrade() {
        Course c = course(1L);
        Student student = student(1L, c);
        Subject subject = subject(1L, c);
        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));
        when(subjectRepository.findById(1L)).thenReturn(Optional.of(subject));
        when(markRepository.findByStudentIdAndSubjectId(1L, 1L)).thenReturn(Optional.empty());
        when(markRepository.save(any(Mark.class))).thenAnswer(inv -> inv.getArgument(0));

        MarkResponse res = service.save(new MarkRequest(1L, 1L, 85, null));   // max defaults to 100

        assertEquals(85.0, res.percentage());
        assertEquals("A", res.grade());
        assertEquals(100, res.maxMarks());
    }
}
