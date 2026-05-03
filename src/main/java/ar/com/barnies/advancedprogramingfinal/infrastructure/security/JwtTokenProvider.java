package ar.com.barnies.advancedprogramingfinal.infrastructure.security;

import ar.com.barnies.advancedprogramingfinal.application.port.out.TokenProvider;
import ar.com.barnies.advancedprogramingfinal.domain.exception.InvalidTokenException;
import ar.com.barnies.advancedprogramingfinal.domain.model.Role;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@Component
public class JwtTokenProvider implements TokenProvider {

    private static final String CLAIM_TYPE = "type";
    private static final String CLAIM_ROLE = "role";
    private static final String TYPE_ACCESS = "access";
    private static final String TYPE_REFRESH = "refresh";

    private final SecretKey signingKey;
    private final Duration accessTtl;
    private final Duration refreshTtl;

    private final ConcurrentMap<String, String> activeRefreshJtis = new ConcurrentHashMap<>();

    public JwtTokenProvider(@Value("${jwt.secret}") String secret,
                            @Value("${jwt.access-token-ttl}") Duration accessTtl,
                            @Value("${jwt.refresh-token-ttl}") Duration refreshTtl) {
        byte[] keyBytes = secret.getBytes(StandardCharsets.UTF_8);
        if (keyBytes.length < 32) {
            throw new IllegalStateException("jwt.secret must be at least 32 bytes for HS256");
        }
        this.signingKey = Keys.hmacShaKeyFor(keyBytes);
        this.accessTtl = accessTtl;
        this.refreshTtl = refreshTtl;
    }

    @Override
    public String issueAccessToken(String username, Role role) {
        Instant now = Instant.now();
        return Jwts.builder()
                .subject(username)
                .claim(CLAIM_TYPE, TYPE_ACCESS)
                .claim(CLAIM_ROLE, role.name())
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plus(accessTtl)))
                .signWith(signingKey, Jwts.SIG.HS256)
                .compact();
    }

    @Override
    public String issueRefreshToken(String username) {
        String jti = UUID.randomUUID().toString();
        Instant now = Instant.now();
        String token = Jwts.builder()
                .subject(username)
                .id(jti)
                .claim(CLAIM_TYPE, TYPE_REFRESH)
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plus(refreshTtl)))
                .signWith(signingKey, Jwts.SIG.HS256)
                .compact();
        activeRefreshJtis.put(jti, username);
        return token;
    }

    @Override
    public long accessTokenTtlSeconds() {
        return accessTtl.toSeconds();
    }

    @Override
    public AccessClaims parseAccessToken(String token) {
        Claims claims = parse(token);
        if (!TYPE_ACCESS.equals(claims.get(CLAIM_TYPE, String.class))) {
            throw new InvalidTokenException("Expected access token");
        }
        String roleName = claims.get(CLAIM_ROLE, String.class);
        if (roleName == null) {
            throw new InvalidTokenException("Missing role claim");
        }
        Role role;
        try {
            role = Role.valueOf(roleName);
        } catch (IllegalArgumentException e) {
            throw new InvalidTokenException("Unknown role: " + roleName);
        }
        return new AccessClaims(claims.getSubject(), role);
    }

    @Override
    public String consumeRefreshToken(String token) {
        Claims claims = parse(token);
        if (!TYPE_REFRESH.equals(claims.get(CLAIM_TYPE, String.class))) {
            throw new InvalidTokenException("Expected refresh token");
        }
        String jti = claims.getId();
        if (jti == null || activeRefreshJtis.remove(jti) == null) {
            throw new InvalidTokenException("Refresh token has been revoked or already used");
        }
        return claims.getSubject();
    }

    private Claims parse(String token) {
        try {
            return Jwts.parser()
                    .verifyWith(signingKey)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
        } catch (JwtException | IllegalArgumentException e) {
            throw new InvalidTokenException("Invalid or expired token");
        }
    }
}
