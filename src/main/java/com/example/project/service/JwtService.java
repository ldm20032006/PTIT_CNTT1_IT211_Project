package com.example.project.service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import io.jsonwebtoken.security.Keys;
import java.security.Key;

import java.util.Date;
import java.util.Map;

@Service
public class JwtService {

    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.expiration}")
    private long expiration;

    @Value("${jwt.refresh-expiration}")
    private long refreshExpiration;

    private Key getSignKey() {
        return Keys.hmacShaKeyFor(
                secret.getBytes());
    }
    public String generateAccessToken(
            String email){

        return Jwts.builder()
                .setClaims(Map.of("type", "access"))
                .setSubject(email)
                .setIssuedAt(new Date())
                .setExpiration(
                        new Date(
                                System.currentTimeMillis()
                                        + expiration))
                .signWith(
                        getSignKey(),
                        SignatureAlgorithm.HS256)
                .compact();
    }

    public String generateRefreshToken(
            String email){

        return Jwts.builder()
                .setClaims(Map.of("type", "refresh"))
                .setSubject(email)
                .setIssuedAt(new Date())
                .setExpiration(
                        new Date(
                                System.currentTimeMillis()
                                        + refreshExpiration))
                .signWith(
                        getSignKey(),
                        SignatureAlgorithm.HS256)
                .compact();
    }

    public String extractEmail(
            String token){

        return extractClaims(token).getSubject();
    }

    public String extractTokenType(String token) {
        Object type = extractClaims(token).get("type");
        return type == null ? null : type.toString();
    }

    public boolean isTokenType(String token, String expectedType) {
        return expectedType.equals(extractTokenType(token));
    }

    public Claims extractClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSignKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    public Date extractExpiration(String token) {
        return extractClaims(token).getExpiration();
    }
}
