package com.university.exams.service;

import com.university.exams.domain.User;
import com.university.exams.dto.auth.LoginRequest;
import com.university.exams.dto.auth.RegisterRequest;
import com.university.exams.repository.UserRepository;
import com.university.exams.security.JwtService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final JwtService jwt;

    public AuthService(UserRepository users, PasswordEncoder encoder, JwtService jwt) {
        this.users = users;
        this.encoder = encoder;
        this.jwt = jwt;
    }

    public Long registerBasic(RegisterRequest req) {
        if (users.existsByEmail(req.email)) {
            throw new IllegalStateException("EMAIL_IN_USE");
        }
        User u = new User();
        u.setEmail(req.email);
        u.setFullName(req.fullName);
        u.setPasswordHash(encoder.encode(req.password));
        u.setRoles("BASIC");
        users.save(u);
        return u.getId();
    }

    public String login(LoginRequest req) {
        User u = users.findByEmail(req.email)
                .orElseThrow(() -> new IllegalArgumentException("BAD_CREDENTIALS"));
        if (!encoder.matches(req.password, u.getPasswordHash())) {
            throw new IllegalArgumentException("BAD_CREDENTIALS");
        }
        return jwt.generateToken(u.getEmail(), u.getRoles());
    }
}
