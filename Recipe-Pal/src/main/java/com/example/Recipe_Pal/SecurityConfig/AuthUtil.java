package com.example.Recipe_Pal.SecurityConfig;

import com.example.Recipe_Pal.Entity.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Component
public class AuthUtil {

    //secretKey

    @Value("${jwt.secretKey}")
    private String jwtSecretKey;

    //header
    private SecretKey getSecretKey(){
        return Keys.hmacShaKeyFor(jwtSecretKey.getBytes(StandardCharsets.UTF_8));
    }

    //body
    public String generateAccessToken(User user){

        return Jwts.builder()
                .subject(user.getUserName())
                .claim("userId",user.getId().toString())
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis()+1000*60*60*3))
                .signWith(getSecretKey())
                .compact();
    }

    public String getUserNameFromToken(String token){

        Claims claims=Jwts.parser().verifyWith(getSecretKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();

        return claims.getSubject();

    }

}
