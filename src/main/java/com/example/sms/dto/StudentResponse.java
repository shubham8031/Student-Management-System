package com.example.sms.dto;

import com.example.sms.model.Student;

public record StudentResponse(Long id, String name, String email, String phone,
                              Integer year, Long courseId, String courseName) {

    public static StudentResponse from(Student s) {
        return new StudentResponse(s.getId(), s.getName(), s.getEmail(), s.getPhone(),
                s.getYear(), s.getCourse().getId(), s.getCourse().getName());
    }
}
