package com.example.sms.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record SubjectRequest(
        @NotBlank(message = "Subject name is required") String name,
        @NotBlank(message = "Subject code is required") String code,
        @NotNull(message = "Course is required") Long courseId,
        Long teacherId) { }
