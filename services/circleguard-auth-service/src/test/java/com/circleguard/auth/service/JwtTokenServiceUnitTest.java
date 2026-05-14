package com.circleguard.auth.service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class JwtTokenServiceUnitTest {

    private static final String SECRET = "my-super-secret-test-key-32-chars-long";

    @Test
    @Tag("unit")
    void generateToken_ShouldIncludeSubjectAndPermissions() {
        JwtTokenService jwtTokenService = new JwtTokenService(SECRET, 3600000);
        UUID anonymousId = UUID.randomUUID();
        var authentication = new UsernamePasswordAuthenticationToken(
                "test-user",
                "password",
                List.of(
                        new SimpleGrantedAuthority("ROLE_STUDENT"),
                        new SimpleGrantedAuthority("identity:lookup")
                )
        );

        String token = jwtTokenService.generateToken(anonymousId, authentication);

        Claims claims = Jwts.parserBuilder()
                .setSigningKey(Keys.hmacShaKeyFor(SECRET.getBytes()))
                .build()
                .parseClaimsJws(token)
                .getBody();

        assertEquals(anonymousId.toString(), claims.getSubject());
        assertNotNull(claims.get("permissions"));
    }
}
