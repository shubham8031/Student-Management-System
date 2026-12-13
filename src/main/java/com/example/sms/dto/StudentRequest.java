package com.example.sms.dto;

import jakarta.validation.constraints.*;

public record StudentRequest(
        @NotBlank(message = "Name is required") String name,
        @NotBlank(message = "Email is required") @Email(message = "Enter a valid email") String email,
        @Pattern(regexp = "^[0-9]{10}$", message = "Phone must be 10 digits") String phone,
        @NotNull(message = "Year is required") @Min(value = 1, message = "Year must be 1 to 6") @Max(value = 6, message = "Year must be 1 to 6") Integer year,
        @NotNull(message = "Course is required") Long courseId) { }
