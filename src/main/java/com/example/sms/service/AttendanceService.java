package com.example.sms.service;

import com.example.sms.dto.*;
import com.example.sms.exception.ResourceNotFoundException;
import com.example.sms.model.Attendance;
import com.example.sms.model.Student;
import com.example.sms.model.Subject;
import com.example.sms.repository.AttendanceRepository;
import com.example.sms.repository.StudentRepository;
import com.example.sms.repository.SubjectRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class AttendanceService {

    /** A student below this percentage is flagged as "low attendance". */
    public static final double LOW_ATTENDANCE_LIMIT = 75.0;

    private final AttendanceRepository attendanceRepository;
    private final StudentRepository studentRepository;
    private final SubjectRepository subjectRepository;

    public AttendanceService(AttendanceRepository attendanceRepository, StudentRepository studentRepository,
                             SubjectRepository subjectRepository) {
        this.attendanceRepository = attendanceRepository;
        this.studentRepository = studentRepository;
        this.subjectRepository = subjectRepository;
    }

    @Transactional
    public void mark(AttendanceRequest req) {
        Subject subject = findSubject(req.subjectId());
        save(findStudent(req.studentId()), subject, req.date(), req.present());
    }

    /** Marks a whole class in one go. */
    @Transactional
    public int markBulk(BulkAttendanceRequest req) {
        Subject subject = findSubject(req.subjectId());
        for (BulkAttendanceRequest.Entry e : req.records()) {
            save(findStudent(e.studentId()), subject, req.date(), e.present());
        }
        return req.records().size();
    }

    @Transactional(readOnly = true)
    public AttendanceReport reportFor(Long studentId) {
        Student student = findStudent(studentId);
        List<AttendanceSummary> subjects = attendanceRepository.summaryForStudent(studentId);

        long total = subjects.stream().mapToLong(AttendanceSummary::totalClasses).sum();
        long attended = subjects.stream().mapToLong(AttendanceSummary::attended).sum();
        double overall = total == 0 ? 0.0 : Math.round(attended * 10000.0 / total) / 100.0;
        boolean low = total > 0 && overall < LOW_ATTENDANCE_LIMIT;

        return new AttendanceReport(student.getId(), student.getName(), subjects, total, attended, overall, low);
    }

    @Transactional(readOnly = true)
    public List<LowAttendanceDto> lowAttendance() {
        return attendanceRepository.findBelow(LOW_ATTENDANCE_LIMIT);
    }

    private void save(Student student, Subject subject, LocalDate date, boolean present) {
        if (!subject.getCourse().getId().equals(student.getCourse().getId())) {
            throw new IllegalArgumentException(student.getName() + " does not study this subject");
        }
        LocalDate day = date == null ? LocalDate.now() : date;
        Attendance a = attendanceRepository
                .findByStudentIdAndSubjectIdAndAttendanceDate(student.getId(), subject.getId(), day)
                .orElseGet(Attendance::new);
        a.setStudent(student);
        a.setSubject(subject);
        a.setAttendanceDate(day);
        a.setPresent(present);
        attendanceRepository.save(a);
    }

    private Student findStudent(Long id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with id " + id));
    }

    private Subject findSubject(Long id) {
        return subjectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Subject not found with id " + id));
    }
}
