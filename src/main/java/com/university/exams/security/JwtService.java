//package com.university.exams.security;
//
//import io.jsonwebtoken.Claims;
//import io.jsonwebtoken.JwtException;
//import io.jsonwebtoken.Jwts;
//import io.jsonwebtoken.SignatureAlgorithm;
//import io.jsonwebtoken.security.Keys;
//
//import javax.crypto.SecretKey;
//import java.time.Instant;
//import java.util.Date;
//import java.util.Map;
//
//public class JwtService {
//    // DEV SECRET ONLY. Put in config/env for real use.
//    private static final SecretKey KEY =
//            Keys.hmacShaKeyFor("dev-secret-key-change-me-please-dev-0123456789".getBytes());
//
//    public String generate(String subject, Map<String, Object> claims) {
//        Instant now = Instant.now();
//        return Jwts.builder()
//                .setSubject(subject)
//                .addClaims(claims)
//                .setIssuedAt(Date.from(now))
//                .setExpiration(Date.from(now.plusSeconds(2 * 60 * 60))) // 2h
//                .signWith(KEY, SignatureAlgorithm.HS256)
//                .compact();
//    }
//
//    public Claims parse(String token) throws JwtException {
//        return Jwts.parserBuilder()
//                .setSigningKey(KEY)
//                .build()
//                .parseClaimsJws(token)
//                .getBody();
//    }
//}


package com.university.exams.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;

@Service
public class JwtService {

    private final SecretKey key;
    private final long expMinutes;

    public JwtService(
            @Value("${app.jwt.secret:dev-secret-change-me-please-dev-secret-change-me-please}") String secret,
            @Value("${app.jwt.exp-minutes:120}") long expMinutes) {
        // Ensure secret is long enough for HS256
        if (secret.length() < 32) {
            secret = String.format("%-32s", secret).replace(' ', '0');
        }
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.expMinutes = expMinutes;
    }

    public String generateToken(String subject, String rolesCsv) {
        Instant now = Instant.now();
        return Jwts.builder()
                .setSubject(subject)
                .claim("roles", rolesCsv)               // e.g. "BASIC", "ADMIN", or "BASIC,ADMIN"
                .setIssuedAt(Date.from(now))
                .setExpiration(Date.from(now.plus(expMinutes, ChronoUnit.MINUTES)))
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }

    public Claims parse(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }
}
