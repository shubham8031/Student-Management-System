package com.example.sms.dto;

import java.util.List;

public record AttendanceReport(Long studentId, String studentName, List<AttendanceSummary> subjects,
                               Long totalClasses, Long attended, Double overallPercentage, boolean low) { }
