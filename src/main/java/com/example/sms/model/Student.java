package com.example.sms.model;

import jakarta.persistence.*;

/** A student. Maps to the "students" table. Each student belongs to one course (foreign key course_id). */
@Entity
@Table(name = "students")
public class Student {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String email;

    private String phone;

    @Column(name = "study_year", nullable = false)
    private Integer year;

    @ManyToOne(optional = false)
    @JoinColumn(name = "course_id", nullable = false)
    private Course course;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public Integer getYear() { return year; }
    public void setYear(Integer year) { this.year = year; }
    public Course getCourse() { return course; }
    public void setCourse(Course course) { this.course = course; }
}
