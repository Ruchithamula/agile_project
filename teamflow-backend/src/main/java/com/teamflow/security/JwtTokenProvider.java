package com.teamflow.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Component
public class JwtTokenProvider {

    private static final Logger log = LoggerFactory.getLogger(JwtTokenProvider.class);

    @Value("${app.jwt.secret}")
    private String jwtSecret;

    @Value("${app.jwt.expiration-ms}")
    private long jwtExpirationMs;

    private SecretKey getSigningKey() {
        return Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
    }

    public String generateToken(Authentication authentication) {
        UserPrincipal principal = (UserPrincipal) authentication.getPrincipal();
        return buildToken(principal.getId(), principal.getUsername(), principal.getEmail());
    }

    public String generateToken(Long userId, String username, String email) {
        return buildToken(userId, username, email);
    }

    private String buildToken(Long userId, String username, String email) {
        Date now = new Date();
        Date expiry = new Date(now.getTime() + jwtExpirationMs);
        return Jwts.builder()
                .setSubject(username)
                .claim("userId", userId)
                .claim("email", email)
                .setIssuedAt(now)
                .setExpiration(expiry)
                .signWith(getSigningKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    public String getUsernameFromToken(String token) { return getClaims(token).getSubject(); }
    public Long getUserIdFromToken(String token) { return getClaims(token).get("userId", Long.class); }

    public boolean validateToken(String token) {
        try { getClaims(token); return true; }
        catch (ExpiredJwtException e)    { log.warn("JWT expired: {}", e.getMessage()); }
        catch (UnsupportedJwtException e){ log.warn("JWT unsupported: {}", e.getMessage()); }
        catch (MalformedJwtException e)  { log.warn("JWT malformed: {}", e.getMessage()); }
        catch (SecurityException e)      { log.warn("JWT invalid sig: {}", e.getMessage()); }
        catch (IllegalArgumentException e){ log.warn("JWT empty: {}", e.getMessage()); }
        return false;
    }

    private Claims getClaims(String token) {
        return Jwts.parserBuilder().setSigningKey(getSigningKey()).build().parseClaimsJws(token).getBody();
    }
}
