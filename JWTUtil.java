package com.TaskManageMentTool_DB.Security;

import java.security.Key;
import java.util.Date;
import org.springframework.stereotype.Component;
import com.TaskManageMentTool_DB.Entity.UserAuth;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;

@Component
public class JWTUtil {

    private final Key key;
    private final long validTime = 12 * 60 * 60 * 1000L;

    public JWTUtil() {
        String secret = "ThisIsAVeryLongAndSecureJwtSecretKeyForHS512AlgorithmThatIsAtLeast64BytesLongForSecurity!!";
        key = Keys.hmacShaKeyFor(secret.getBytes());
    }

    public String generateToken(UserAuth user) {
        Date now = new Date();
        Date expire = new Date(now.getTime() + validTime);
        return Jwts.builder()
                .setSubject(user.getUserOfficialEmail())
                .setIssuedAt(now)
                .setExpiration(expire)
                .signWith(key, SignatureAlgorithm.HS512)
                .compact();
    }

    public boolean validateToken(String token) {
        try {
            Jwts.parserBuilder()
                    .setSigningKey(key)
                    .build()
                    .parseClaimsJws(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public Claims getClaim(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    public String getUserEmail(String token) {
        return getClaim(token).getSubject();
    }

    public String extractToken(String header) {
        if (header != null && header.startsWith("Bearer ")) {
            return header.substring(7);
        }
        return null;
    }
}