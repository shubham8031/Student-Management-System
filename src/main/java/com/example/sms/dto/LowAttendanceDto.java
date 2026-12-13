package com.example.sms.dto;

public record LowAttendanceDto(Long studentId, String studentName, Long totalClasses, Long attended, Double percentage) { }
