package com.inventory.management.system.security;


import com.inventory.management.system.entity.User;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Date;

@Component
public class JwtUtil {
    @Value("${jwt.key}")
    private String jwtSecret;

    @Value("${jwt.expiration}")
    private long jwtExpiration;

    
     //Generates a JWT token for the authenticated user using the required claims.
     
    public String generateToken(String email, String role) {
        return Jwts.builder()
                .setSubject(email) // Uses the email string directly
                .claim("role", role) // Uses the role string directly
                .setIssuedAt(new Date())
                .setExpiration(new Date(new Date().getTime() + this.jwtExpiration))
                .signWith(Keys.hmacShaKeyFor(jwtSecret.getBytes()), SignatureAlgorithm.HS256)
                .compact();
    }

    public boolean validateToken(String token) {
        try {
            Jwts.parserBuilder()
                    .setSigningKey(jwtSecret.getBytes())
                    .build()
                    .parseClaimsJws(token);
            return true;
        } catch (JwtException e) {
            return false;
        }
    }
    public String getEmailFromToken(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(jwtSecret.getBytes())
                .build()
                .parseClaimsJws(token)
                .getBody()
                .getSubject();
    }
}
