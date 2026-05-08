package com.dashboard.vacuum_distillation.service.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.security.Key;
import java.util.Date;
import java.util.function.Function;

@Service
public class JwtService {

    @Value("${security.jwt.secret-key}")
    private String secretKey;

    @Value("${security.jwt.expiration-time}")
    private long jwtExpiration;


    private Key getSigningKey(){
        return Keys.hmacShaKeyFor(secretKey.getBytes());
    }

    public String generateToken(String username){
        long now = System.currentTimeMillis();
        Date expiryDate = new Date(now + jwtExpiration);
        return Jwts.builder()
                .subject(username)          // Replaces setSubject
                .issuedAt(new Date(now))       // Replaces setIssuedAt
                .expiration(expiryDate)   // Replaces setExpiration
                .signWith(getSigningKey())   // Ensure getSigningKey returns a SecretKey
                .compact();
    }

    public String extractUsername(String token){
        return Jwts.parser()
                .verifyWith((SecretKey) getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload()
                .getSubject();
    }

    public boolean isTokenValid(String token, String username){
        return extractUsername(token).equals(username);
    }
}
