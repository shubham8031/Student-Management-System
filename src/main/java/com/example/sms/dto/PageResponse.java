package com.example.sms.dto;

import org.springframework.data.domain.Page;

import java.util.List;

/** A simple wrapper so the frontend gets the page content plus paging information. */
public record PageResponse<T>(List<T> content, int page, int size, long totalElements, int totalPages) {

    public static <T> PageResponse<T> from(Page<T> p) {
        return new PageResponse<>(p.getContent(), p.getNumber(), p.getSize(), p.getTotalElements(), p.getTotalPages());
    }
}
