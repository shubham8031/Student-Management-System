package com.example.sms.dto;

import jakarta.validation.constraints.NotBlank;

public record CourseRequest(@NotBlank(message = "Course name is required") String name) { }
