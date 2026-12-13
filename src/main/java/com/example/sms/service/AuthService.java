package com.example.sms.service;

import com.example.sms.dto.CreateLoginRequest;
import com.example.sms.dto.LoginRequest;
import com.example.sms.dto.LoginResponse;
import com.example.sms.exception.DuplicateResourceException;
import com.example.sms.exception.ResourceNotFoundException;
import com.example.sms.model.AppUser;
import com.example.sms.model.Role;
import com.example.sms.repository.StudentRepository;
import com.example.sms.repository.UserRepository;
import com.example.sms.security.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final StudentRepository studentRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(AuthenticationManager authenticationManager, UserRepository userRepository,
                       StudentRepository studentRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.authenticationManager = authenticationManager;
        this.userRepository = userRepository;
        this.studentRepository = studentRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    /** Checks username and password, then gives back a JWT token. */
    public LoginResponse login(LoginRequest req) {
        // Throws BadCredentialsException if the username or password is wrong
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(req.username(), req.password()));
        AppUser user = userRepository.findByUsername(req.username())
                .orElseThrow(() -> new BadCredentialsException("Wrong username or password"));
        String token = jwtService.generateToken(user.getUsername(), user.getRole().name());
        return new LoginResponse(token, user.getUsername(), user.getRole().name(), user.getStudentId());
    }

    /** Admin creates a login for an existing student. */
    @Transactional
    public void createStudentLogin(CreateLoginRequest req) {
        if (!studentRepository.existsById(req.studentId())) {
            throw new ResourceNotFoundException("Student not found with id " + req.studentId());
        }
        if (userRepository.existsByStudentId(req.studentId())) {
            throw new DuplicateResourceException("This student already has a login");
        }
        if (userRepository.existsByUsername(req.username())) {
            throw new DuplicateResourceException("This username is already taken");
        }
        userRepository.save(new AppUser(req.username(), passwordEncoder.encode(req.password()), Role.STUDENT, req.studentId()));
    }
}
