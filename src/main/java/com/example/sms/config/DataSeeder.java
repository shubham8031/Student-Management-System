package com.example.sms.config;

import com.example.sms.model.AppUser;
import com.example.sms.model.Course;
import com.example.sms.model.Role;
import com.example.sms.repository.CourseRepository;
import com.example.sms.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

/** Runs once at startup: creates the first admin login and a few courses if the database is empty. */
@Component
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final UserRepository userRepository;
    private final CourseRepository courseRepository;
    private final PasswordEncoder passwordEncoder;
    private final String adminUsername;
    private final String adminPassword;

    public DataSeeder(UserRepository userRepository, CourseRepository courseRepository,
                      PasswordEncoder passwordEncoder,
                      @Value("${app.admin.username}") String adminUsername,
                      @Value("${app.admin.password}") String adminPassword) {
        this.userRepository = userRepository;
        this.courseRepository = courseRepository;
        this.passwordEncoder = passwordEncoder;
        this.adminUsername = adminUsername;
        this.adminPassword = adminPassword;
    }

    @Override
    public void run(String... args) {
        if (!userRepository.existsByUsername(adminUsername)) {
            userRepository.save(new AppUser(adminUsername, passwordEncoder.encode(adminPassword), Role.ADMIN, null));
            log.warn("Admin user '{}' created. Change the password using ADMIN_PASSWORD before real use.", adminUsername);
        }
        if (courseRepository.count() == 0) {
            courseRepository.saveAll(List.of(new Course("B.Tech CSE"), new Course("B.Tech IT"), new Course("BCA")));
        }
    }
}
