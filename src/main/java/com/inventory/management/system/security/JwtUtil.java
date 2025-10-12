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

    /**
     * Generates a JWT token for the authenticated user using the required claims.
     * This updated signature allows you to pass the email and role strings directly,
     * resolving the type incompatibility error you were facing.
     * * @param email The user's email, used as the subject (sub) of the JWT.
     * @param role The user's role, added as a custom claim.
     * @return The signed JWT string.
     */
    public String generateToken(String email, String role) {
        return Jwts.builder()
                .setSubject(email) // Use the email string directly
                .claim("role", role) // Use the role string directly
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
