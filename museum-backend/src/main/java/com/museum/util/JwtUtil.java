package com.museum.util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Component
public class JwtUtil {
    
    @Value("${jwt.secret}")
    private String secret;
    
    @Value("${jwt.expiration}")
    private Long expiration;

    private SecretKey getSigningKey() {
        // HS512需要至少512位（64字节）的密钥
        byte[] keyBytes = secret.getBytes();
        
        // 如果密钥长度不足64字节，使用SHA-256哈希扩展到64字节
        if (keyBytes.length < 64) {
            try {
                java.security.MessageDigest digest = java.security.MessageDigest.getInstance("SHA-256");
                byte[] hash = digest.digest(keyBytes);
                
                // 如果哈希后还不够64字节，重复哈希并拼接
                if (hash.length < 64) {
                    byte[] extended = new byte[64];
                    System.arraycopy(hash, 0, extended, 0, hash.length);
                    // 用哈希值填充剩余部分
                    byte[] secondHash = digest.digest(hash);
                    System.arraycopy(secondHash, 0, extended, hash.length, Math.min(secondHash.length, 64 - hash.length));
                    keyBytes = extended;
                } else {
                    keyBytes = hash;
                }
            } catch (Exception e) {
                throw new RuntimeException("Failed to generate signing key", e);
            }
        } else if (keyBytes.length > 64) {
            // 如果密钥超过64字节，截取前64字节
            byte[] truncated = new byte[64];
            System.arraycopy(keyBytes, 0, truncated, 0, 64);
            keyBytes = truncated;
        }
        
        return Keys.hmacShaKeyFor(keyBytes);
    }

    public String generateToken(Long userId, String username, String roleCode) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", userId);
        claims.put("username", username);
        claims.put("roleCode", roleCode);
        return createToken(claims);
    }

    private String createToken(Map<String, Object> claims) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + expiration);
        return Jwts.builder()
                .setClaims(claims)
                .setIssuedAt(now)
                .setExpiration(expiryDate)
                .signWith(getSigningKey(), SignatureAlgorithm.HS512)
                .compact();
    }

    public Claims getClaimsFromToken(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    public Long getUserIdFromToken(String token) {
        Claims claims = getClaimsFromToken(token);
        return Long.valueOf(claims.get("userId").toString());
    }

    public String getUsernameFromToken(String token) {
        Claims claims = getClaimsFromToken(token);
        return claims.get("username").toString();
    }

    public String getRoleCodeFromToken(String token) {
        Claims claims = getClaimsFromToken(token);
        return claims.get("roleCode").toString();
    }

    public Boolean validateToken(String token) {
        try {
            Claims claims = getClaimsFromToken(token);
            return !claims.getExpiration().before(new Date());
        } catch (Exception e) {
            return false;
        }
    }
}

