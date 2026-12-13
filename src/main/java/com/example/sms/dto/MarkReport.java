package com.example.sms.dto;

import java.util.List;

/** All marks of one student plus the total, percentage and overall grade. */
public record MarkReport(Long studentId, String studentName, List<MarkResponse> marks,
                         Long totalObtained, Long totalMax, Double percentage, String grade) { }
