package com.example.sms.security;

import com.example.sms.exception.ResourceNotFoundException;
import com.example.sms.model.AppUser;
import com.example.sms.model.Role;
import com.example.sms.repository.UserRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

/** Helper to find out who is making the current request. */
@Component
public class CurrentUser {

    private final UserRepository userRepository;

    public CurrentUser(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public AppUser get() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return userRepository.findByUsername(auth.getName())
                .orElseThrow(() -> new AccessDeniedException("Not logged in"));
    }

    /** The student id linked to this login (only for STUDENT accounts). */
    public Long myStudentId() {
        Long id = get().getStudentId();
        if (id == null) throw new ResourceNotFoundException("No student profile is linked to this login");
        return id;
    }

    /** Admins can see everything. A student can only see their own data. */
    public void checkAccess(Long studentId) {
        AppUser user = get();
        if (user.getRole() == Role.ADMIN) return;
        if (!studentId.equals(user.getStudentId())) {
            throw new AccessDeniedException("You can only see your own data");
        }
    }
}
