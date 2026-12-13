package com.example.sms.service;

import com.example.sms.dto.SubjectAverageDto;
import com.example.sms.dto.TopperDto;
import com.example.sms.repository.MarkRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ReportService {

    private final MarkRepository markRepository;

    public ReportService(MarkRepository markRepository) {
        this.markRepository = markRepository;
    }

    public List<TopperDto> toppers(int limit) {
        int safeLimit = Math.min(Math.max(limit, 1), 50);
        return markRepository.findToppers(PageRequest.of(0, safeLimit));
    }

    public List<SubjectAverageDto> subjectAverages() {
        return markRepository.findSubjectAverages();
    }
}
