package com.example.sms.repository;

import com.example.sms.dto.AttendanceSummary;
import com.example.sms.dto.LowAttendanceDto;
import com.example.sms.model.Attendance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface AttendanceRepository extends JpaRepository<Attendance, Long> {

    Optional<Attendance> findByStudentIdAndSubjectIdAndAttendanceDate(Long studentId, Long subjectId, LocalDate date);

    void deleteByStudentId(Long studentId);

    // Attendance per subject for one student
    @Query("SELECT new com.example.sms.dto.AttendanceSummary(sub.name, COUNT(a), "
         + "SUM(CASE WHEN a.present = true THEN 1 ELSE 0 END), "
         + "SUM(CASE WHEN a.present = true THEN 1 ELSE 0 END) * 100.0 / COUNT(a)) "
         + "FROM Attendance a JOIN a.subject sub "
         + "WHERE a.student.id = :studentId "
         + "GROUP BY sub.id, sub.name ORDER BY sub.name")
    List<AttendanceSummary> summaryForStudent(@Param("studentId") Long studentId);

    // Students whose overall attendance is below the threshold (GROUP BY + HAVING)
    @Query("SELECT new com.example.sms.dto.LowAttendanceDto(s.id, s.name, COUNT(a), "
         + "SUM(CASE WHEN a.present = true THEN 1 ELSE 0 END), "
         + "SUM(CASE WHEN a.present = true THEN 1 ELSE 0 END) * 100.0 / COUNT(a)) "
         + "FROM Attendance a JOIN a.student s "
         + "GROUP BY s.id, s.name "
         + "HAVING SUM(CASE WHEN a.present = true THEN 1 ELSE 0 END) * 100.0 / COUNT(a) < :threshold "
         + "ORDER BY s.name")
    List<LowAttendanceDto> findBelow(@Param("threshold") double threshold);
}
