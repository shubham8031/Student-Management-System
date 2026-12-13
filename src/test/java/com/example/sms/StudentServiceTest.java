package com.example.sms;

import com.example.sms.dto.StudentRequest;
import com.example.sms.dto.StudentResponse;
import com.example.sms.exception.DuplicateResourceException;
import com.example.sms.exception.ResourceNotFoundException;
import com.example.sms.model.Course;
import com.example.sms.model.Student;
import com.example.sms.repository.*;
import com.example.sms.service.StudentService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StudentServiceTest {

    @Mock StudentRepository studentRepository;
    @Mock CourseRepository courseRepository;
    @Mock MarkRepository markRepository;
    @Mock AttendanceRepository attendanceRepository;
    @Mock UserRepository userRepository;
    @InjectMocks StudentService service;

    @Test
    void createRejectsDuplicateEmail() {
        when(studentRepository.existsByEmailIgnoreCase("a@b.com")).thenReturn(true);
        StudentRequest req = new StudentRequest("Asha", "a@b.com", null, 1, 1L);

        assertThrows(DuplicateResourceException.class, () -> service.create(req));
        verify(studentRepository, never()).save(any());
    }

    @Test
    void createSavesStudentWithCourse() {
        Course course = new Course("BCA");
        course.setId(1L);
        when(studentRepository.existsByEmailIgnoreCase("a@b.com")).thenReturn(false);
        when(courseRepository.findById(1L)).thenReturn(Optional.of(course));
        when(studentRepository.save(any(Student.class))).thenAnswer(inv -> {
            Student s = inv.getArgument(0);
            s.setId(10L);
            return s;
        });

        StudentResponse res = service.create(new StudentRequest("Rahul", "a@b.com", "9876543210", 2, 1L));

        assertEquals(10L, res.id());
        assertEquals("BCA", res.courseName());
    }

    @Test
    void getByIdThrowsWhenStudentMissing() {
        when(studentRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.getById(99L));
    }

    @Test
    void deleteRemovesMarksAttendanceAndLoginFirst() {
        Course course = new Course("BCA");
        course.setId(1L);
        Student student = new Student();
        student.setId(5L);
        student.setCourse(course);
        when(studentRepository.findById(5L)).thenReturn(Optional.of(student));

        service.delete(5L);

        verify(markRepository).deleteByStudentId(5L);
        verify(attendanceRepository).deleteByStudentId(5L);
        verify(userRepository).deleteByStudentId(5L);
        verify(studentRepository).delete(student);
    }
}
