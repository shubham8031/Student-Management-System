package com.example.sms.dto;

public record LoginResponse(String token, String username, String role, Long studentId) { }
