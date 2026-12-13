package com.example.sms.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.List;

/** Mark attendance for many students of one subject on one date in a single request. */
public record BulkAttendanceRequest(
        @NotNull(message = "Subject is required") Long subjectId,
        LocalDate date,
        @NotEmpty(message = "Add at least one student") @Valid List<Entry> records) {

    public record Entry(
            @NotNull(message = "Student is required") Long studentId,
            @NotNull(message = "Present or absent is required") Boolean present) { }
}
