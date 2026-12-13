package com.example.sms.controller;

import com.example.sms.dto.SubjectAverageDto;
import com.example.sms.dto.TopperDto;
import com.example.sms.service.ReportService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reports")
@PreAuthorize("hasRole('ADMIN')")
public class ReportController {

    private final ReportService service;

    public ReportController(ReportService service) {
        this.service = service;
    }

    @GetMapping("/toppers")
    public List<TopperDto> toppers(@RequestParam(defaultValue = "5") int limit) {
        return service.toppers(limit);
    }

    @GetMapping("/subject-averages")
    public List<SubjectAverageDto> subjectAverages() {
        return service.subjectAverages();
    }
}
