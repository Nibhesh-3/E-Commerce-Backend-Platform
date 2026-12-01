package com.example.ecommerce.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import java.security.Key;
import java.util.Date;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class JwtService {
    private final Key key; private final long expirationMs;
    public JwtService(@Value("${app.jwt.secret}") String secret,@Value("${app.jwt.expiration-ms}") long expirationMs){
        byte[] bytes;
        try { bytes=Decoders.BASE64.decode(secret); if(bytes.length<32) throw new IllegalArgumentException(); }
        catch(Exception ignored){bytes=secret.getBytes(java.nio.charset.StandardCharsets.UTF_8);}
        if(bytes.length<32) throw new IllegalStateException("JWT_SECRET must be at least 32 bytes");
        this.key=Keys.hmacShaKeyFor(bytes); this.expirationMs=expirationMs;
    }
    public String generate(String subject){Date now=new Date();return Jwts.builder().subject(subject).issuedAt(now).expiration(new Date(now.getTime()+expirationMs)).signWith(key).compact();}
    public String subject(String token){return claims(token).getSubject();}
    public boolean valid(String token){try{return claims(token).getExpiration().after(new Date());}catch(Exception e){return false;}}
    private Claims claims(String token){return Jwts.parser().verifyWith((javax.crypto.SecretKey)key).build().parseSignedClaims(token).getPayload();}
}
