package com.example.demo.services;

import java.nio.charset.StandardCharsets;
import java.util.Date;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

@Service
public class JwtService 
{
	private final SecretKey secretKey;
	
	public JwtService(@Value("${jwt.secret}") String secret) {
		this.secretKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
	}
	
	public String generateToken(Long userId, String email, String role) {
		return Jwts.builder().subject(String.valueOf(userId)).claim("email", email).claim("role", role).issuedAt(new Date()).expiration(new Date(System.currentTimeMillis() + 1000L * 60 * 60 * 24)).signWith(secretKey).compact();
	}
	
	public Jws<Claims> validateToken(String token) {

	    return Jwts.parser()
	            .verifyWith(secretKey)
	            .build()
	            .parseSignedClaims(token);
	}
}