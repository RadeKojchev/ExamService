//package com.university.exams.rest;
//
//import com.university.exams.dto.auth.AuthResponse;
//import com.university.exams.dto.auth.LoginRequest;
//import com.university.exams.dto.auth.RegisterRequest;
//import com.university.exams.service.AuthService;
//import jakarta.validation.Valid;
//import org.springframework.http.HttpStatus;
//import org.springframework.http.ResponseEntity;
//import org.springframework.web.bind.annotation.*;
//
//import java.util.Map;
//
//@RestController
//@RequestMapping("/api/auth")
//public class AuthController {
//
//    private final AuthService auth;
//
//    public AuthController(AuthService auth) {
//        this.auth = auth;
//    }
//
//    @PostMapping("/register")
//    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest req) {
//        Long id = auth.register(req);
//        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("id", id));
//    }
//
//    @PostMapping("/login")
//    public AuthResponse login(@Valid @RequestBody LoginRequest req) {
//        return new AuthResponse(auth.login(req));
//    }
//
//    @DeleteMapping("/account")
//    public ResponseEntity<?> delete(@RequestParam String email) {
//        auth.deregister(email);
//        return ResponseEntity.noContent().build();
//    }
//}

package com.university.exams.rest;

import com.university.exams.domain.User;
import com.university.exams.dto.auth.LoginRequest;
import com.university.exams.dto.auth.RegisterRequest;
import com.university.exams.repository.UserRepository;
import com.university.exams.security.JwtService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Objects;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final JwtService jwt;
    private final String adminSecret; // dev-only shared secret to create admins

    public AuthController(UserRepository users,
                          PasswordEncoder encoder,
                          JwtService jwt,
                          @Value("${app.admin.secret:letmein}") String adminSecret) {
        this.users = users;
        this.encoder = encoder;
        this.jwt = jwt;
        this.adminSecret = adminSecret;
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest req) {
        if (users.existsByEmail(req.email)) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("error", "EMAIL_IN_USE"));
        }
        User u = new User();
        u.setEmail(req.email);
        u.setFullName(req.fullName);
        u.setPasswordHash(encoder.encode(req.password));
        u.setRoles("BASIC"); // default role
        users.save(u);
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("id", u.getId()));
    }

    /**
     * Create an ADMIN user (dev only).
     * Send header: X-ADMIN-SECRET: {app.admin.secret}
     */
    @PostMapping("/register-admin")
    public ResponseEntity<?> registerAdmin(@RequestHeader("X-ADMIN-SECRET") String secret,
                                           @Valid @RequestBody RegisterRequest req) {
        if (!Objects.equals(secret, adminSecret)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("error", "BAD_SECRET"));
        }
        if (users.existsByEmail(req.email)) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("error", "EMAIL_IN_USE"));
        }
        User u = new User();
        u.setEmail(req.email);
        u.setFullName(req.fullName);
        u.setPasswordHash(encoder.encode(req.password));
        u.setRoles("ADMIN");
        users.save(u);
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("id", u.getId()));
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest req) {
        User u = users.findByEmail(req.email).orElse(null);
        if (u == null || !encoder.matches(req.password, u.getPasswordHash())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "BAD_CREDENTIALS"));
        }
        String token = jwt.generateToken(u.getEmail(), u.getRoles()); // includes roles claim
        return ResponseEntity.ok(Map.of("token", token));
    }
}
