package com.example.mall.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Component
public class JwtUtil {
    private final SecretKey key;
    private final long expireSeconds;
    public JwtUtil(@Value("${mall.jwt.secret}") String secret, @Value("${mall.jwt.expire-seconds}") long expireSeconds) { key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8)); this.expireSeconds = expireSeconds; }
    public String createToken(LoginUser user) { Date now = new Date(); return Jwts.builder().subject(String.valueOf(user.id())).claim("username", user.username()).claim("role", user.role()).issuedAt(now).expiration(new Date(now.getTime() + expireSeconds * 1000)).signWith(key).compact(); }
    public LoginUser parse(String token) { Claims claims = Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload(); return new LoginUser(Long.valueOf(claims.getSubject()), claims.get("username", String.class), claims.get("role", String.class)); }
}
