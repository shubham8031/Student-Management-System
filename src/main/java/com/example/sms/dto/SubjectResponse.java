package com.example.sms.dto;

import com.example.sms.model.Subject;

public record SubjectResponse(Long id, String name, String code, Long courseId, String courseName,
                              Long teacherId, String teacherName) {

    public static SubjectResponse from(Subject s) {
        return new SubjectResponse(s.getId(), s.getName(), s.getCode(),
                s.getCourse().getId(), s.getCourse().getName(),
                s.getTeacher() == null ? null : s.getTeacher().getId(),
                s.getTeacher() == null ? null : s.getTeacher().getName());
    }
}
