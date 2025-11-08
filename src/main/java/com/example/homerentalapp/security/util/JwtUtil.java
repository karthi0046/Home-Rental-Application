package com.example.homerentalapp.security.util;

import java.util.Date;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.example.homerentalapp.model.User;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;

import java.nio.charset.StandardCharsets;
import java.security.Key;

@Component
public class JwtUtil {

//	private final Key key = Keys.secretKeyFor(SignatureAlgorithm.HS256);
	private final Key key = Keys.hmacShaKeyFor("your-very-secret-key-must-be-at-least-256-bits".getBytes());

    private final long EXPIRATION_TIME = 86400000; // 1 day

    //Updated method to include email + role in the token
    public String generateToken(User user) {
        return Jwts.builder()
                .setSubject(user.getEmail())
                .claim("role", user.getRole().name()) // <- store role
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + EXPIRATION_TIME))
                .signWith(key)
                .compact();
    }

    //  Get email (from subject)y
    public String extractEmail(String token) {
        return extractAllClaims(token).getSubject();
    }

    //  Get role (custom claim)
    public String extractRole(String token) {
        return extractAllClaims(token).get("role", String.class);
    }

    //  Validate token
    public boolean validateToken(String token) {
        try {
            extractAllClaims(token); // will throw if invalid
            return true;
        } catch (JwtException e) {
            return false;
        }
    }

    //  Internal helper to parse claims
    private Claims extractAllClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }
	
}



