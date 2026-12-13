package com.example.sms.dto;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record AttendanceRequest(
        @NotNull(message = "Student is required") Long studentId,
        @NotNull(message = "Subject is required") Long subjectId,
        LocalDate date,
        @NotNull(message = "Present or absent is required") Boolean present) { }
