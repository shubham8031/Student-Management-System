package com.example.sms.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateLoginRequest(
        @NotNull(message = "Student is required") Long studentId,
        @NotBlank(message = "Username is required") @Size(min = 3, message = "Username needs at least 3 characters") String username,
        @NotBlank(message = "Password is required") @Size(min = 6, message = "Password needs at least 6 characters") String password) { }
