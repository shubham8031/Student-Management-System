package com.example.sms.controller;

import com.example.sms.dto.MarkReport;
import com.example.sms.dto.MarkRequest;
import com.example.sms.dto.MarkResponse;
import com.example.sms.security.CurrentUser;
import com.example.sms.service.MarkService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/marks")
public class MarkController {

    private final MarkService service;
    private final CurrentUser currentUser;

    public MarkController(MarkService service, CurrentUser currentUser) {
        this.service = service;
        this.currentUser = currentUser;
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public MarkResponse save(@Valid @RequestBody MarkRequest request) {
        return service.save(request);
    }

    @GetMapping("/me")
    public MarkReport mine() {
        return service.reportFor(currentUser.myStudentId());
    }

    @GetMapping("/student/{studentId}")
    public MarkReport forStudent(@PathVariable Long studentId) {
        currentUser.checkAccess(studentId);
        return service.reportFor(studentId);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
