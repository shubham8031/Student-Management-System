package com.example.sms.repository;

import com.example.sms.dto.SubjectAverageDto;
import com.example.sms.dto.TopperDto;
import com.example.sms.model.Mark;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface MarkRepository extends JpaRepository<Mark, Long> {

    Optional<Mark> findByStudentIdAndSubjectId(Long studentId, Long subjectId);

    List<Mark> findByStudentId(Long studentId);

    void deleteByStudentId(Long studentId);

    // Toppers: total marks per student (JOIN marks, students, courses + GROUP BY), best percentage first
    @Query("SELECT new com.example.sms.dto.TopperDto(s.id, s.name, c.name, SUM(m.marksObtained), SUM(m.maxMarks), "
         + "SUM(m.marksObtained) * 100.0 / SUM(m.maxMarks)) "
         + "FROM Mark m JOIN m.student s JOIN s.course c "
         + "GROUP BY s.id, s.name, c.name "
         + "ORDER BY SUM(m.marksObtained) * 100.0 / SUM(m.maxMarks) DESC")
    List<TopperDto> findToppers(Pageable pageable);

    // Average percentage per subject
    @Query("SELECT new com.example.sms.dto.SubjectAverageDto(sub.name, AVG(m.marksObtained * 100.0 / m.maxMarks), COUNT(m)) "
         + "FROM Mark m JOIN m.subject sub "
         + "GROUP BY sub.id, sub.name ORDER BY sub.name")
    List<SubjectAverageDto> findSubjectAverages();
}
