package com.example.sms.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record MarkRequest(
        @NotNull(message = "Student is required") Long studentId,
        @NotNull(message = "Subject is required") Long subjectId,
        @NotNull(message = "Marks are required") @Min(value = 0, message = "Marks cannot be negative") Integer marksObtained,
        @Min(value = 1, message = "Maximum marks must be at least 1") Integer maxMarks) { }
