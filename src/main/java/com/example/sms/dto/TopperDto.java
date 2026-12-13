package com.example.sms.dto;

public record TopperDto(Long studentId, String studentName, String courseName,
                        Long totalObtained, Long totalMax, Double percentage) { }
