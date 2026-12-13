package com.example.sms.dto;

/** Result of the GROUP BY query: course name and how many students it has. */
public record CourseStat(String courseName, Long studentCount) { }
