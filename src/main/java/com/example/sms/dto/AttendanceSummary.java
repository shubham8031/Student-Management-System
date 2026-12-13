package com.example.sms.dto;

/** Attendance of one student in one subject (built by a GROUP BY query). */
public record AttendanceSummary(String subjectName, Long totalClasses, Long attended, Double percentage) { }
