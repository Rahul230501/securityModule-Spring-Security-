package com.auth.backend.authentication.security;

import com.auth.backend.authentication.entities.User;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import lombok.Getter;
import lombok.Setter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.sql.Date;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@Getter
@Setter
public class JwtService {

    private final SecretKey key;
    private final long accessTtlSecond;
    private final long refreshTtlSecond;
    private final String issuer;

    public JwtService(@Value("${security.jwt.secret}") String key,
                      @Value("${security.jwt.access-ttl-second}") long accessTtlSecond,
                      @Value("${security.jwt.refresh-ttl-second}")long refreshTtlSecond,
                      @Value("${security.jwt.issuer}")String issuer) {
         if(key==null || key.length()<64){
             throw new IllegalArgumentException("Invalid secret key");
         }
         this.key = Keys.hmacShaKeyFor(key.getBytes(StandardCharsets.UTF_8));
        this.accessTtlSecond = accessTtlSecond;
        this.refreshTtlSecond = refreshTtlSecond;
        this.issuer = issuer;
    }

    // Generate token

    public String generateToken(User user){
        Instant now = Instant.now();
        List<String> roles = user.getRoles()==null ? List.of():
                user.getRoles().stream().map(role->role.getName()).toList();
        return Jwts.builder()
                .id(UUID.randomUUID().toString())
                .subject(user.getId().toString())
                .issuer(issuer)
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plusSeconds(accessTtlSecond)))
                .claim("role",roles)
                .claim("type","access")
                .claim("email",user.getEmail())
                .signWith(key, SignatureAlgorithm.HS512)
                .compact();
    }

    // generate refresh token
    public String generateRefreshToken(User user , String refreshId){
        Instant now = Instant.now();
        return Jwts.builder()
                .id(refreshId)
                .subject(user.getId().toString())
                .issuer(issuer)
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plusSeconds(refreshTtlSecond)))
                .claim("type","refresh")
                .signWith(key, SignatureAlgorithm.HS512)
                .compact();
    }

    //  parse token
    public Jws<Claims> parseToken(String token){
        try{
            return Jwts.parser().verifyWith(key).build().parseSignedClaims(token);
        }catch (JwtException e){
            throw e;
        }
    }

    // check access token
    public boolean isAccessToken(String token){
        Claims c  = parseToken(token).getPayload();
        return "access".equals(c.get("type"));
    }

   // check refresh token
    public boolean isRefreshToken(String token){
        Claims c  = parseToken(token).getPayload();
        return "refresh".equals(c.get("type"));
    }

    //get user id
    public UUID getUserId(String token){
        Claims c  = parseToken(token).getPayload();
        return UUID.fromString(c.getSubject());
    }

    // get token id

    public UUID getTokenId(String token){
        Claims c = parseToken(token).getPayload();
        return UUID.fromString(c.getId());
    }
    public String getJti(String token){
        Claims c = parseToken(token).getPayload();
        return c.getId();
    }



}
