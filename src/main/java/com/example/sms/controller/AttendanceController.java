package com.example.sms.controller;

import com.example.sms.dto.AttendanceReport;
import com.example.sms.dto.AttendanceRequest;
import com.example.sms.dto.BulkAttendanceRequest;
import com.example.sms.dto.LowAttendanceDto;
import com.example.sms.security.CurrentUser;
import com.example.sms.service.AttendanceService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/attendance")
public class AttendanceController {

    private final AttendanceService service;
    private final CurrentUser currentUser;

    public AttendanceController(AttendanceService service, CurrentUser currentUser) {
        this.service = service;
        this.currentUser = currentUser;
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, String> mark(@Valid @RequestBody AttendanceRequest request) {
        service.mark(request);
        return Map.of("message", "Attendance saved");
    }

    @PostMapping("/bulk")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Object> markBulk(@Valid @RequestBody BulkAttendanceRequest request) {
        int count = service.markBulk(request);
        return Map.of("message", "Attendance saved for " + count + " students");
    }

    @GetMapping("/me")
    public AttendanceReport mine() {
        return service.reportFor(currentUser.myStudentId());
    }

    @GetMapping("/student/{studentId}")
    public AttendanceReport forStudent(@PathVariable Long studentId) {
        currentUser.checkAccess(studentId);
        return service.reportFor(studentId);
    }

    @GetMapping("/low")
    @PreAuthorize("hasRole('ADMIN')")
    public List<LowAttendanceDto> low() {
        return service.lowAttendance();
    }
}
