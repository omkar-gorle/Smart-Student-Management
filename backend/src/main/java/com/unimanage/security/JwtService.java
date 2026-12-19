package com.unimanage.security;

import com.unimanage.entity.UserAccount;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Service
public class JwtService {
    private final SecretKey key;
    private final long expirationMs;
    public JwtService(@Value("${app.jwt.secret}") String secret, @Value("${app.jwt.expiration-ms}") long expirationMs){
        if(secret == null || secret.length()<32) throw new IllegalArgumentException("JWT_SECRET must contain at least 32 characters");
        this.key=Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.expirationMs=expirationMs;
    }
    public String generate(UserAccount u){
        var now=new Date();
        return Jwts.builder().subject(u.getUsername()).claim("role",u.getRole().name())
            .issuedAt(now).expiration(new Date(now.getTime()+expirationMs)).signWith(key,Jwts.SIG.HS256).compact();
    }
    public Jws<Claims> parse(String token){return Jwts.parser().verifyWith(key).build().parseSignedClaims(token);}
}
