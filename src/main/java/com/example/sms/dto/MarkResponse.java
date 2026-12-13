package com.example.sms.dto;

public record MarkResponse(Long id, String subjectName, String subjectCode,
                           Integer marksObtained, Integer maxMarks, Double percentage, String grade) { }
