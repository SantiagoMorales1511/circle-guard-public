package com.circleguard.gateway.service;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Date;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class QrValidationServiceUnitTest {

    private static final String QR_SECRET = "my-qr-secret-key-for-tests-1234567890";

    @Mock
    private StringRedisTemplate redisTemplate;

    @Mock
    private ValueOperations<String, String> valueOperations;

    @Test
    @Tag("unit")
    void validateToken_ShouldReturnGreenForSafeUser() {
        QrValidationService service = new QrValidationService(redisTemplate);
        ReflectionTestUtils.setField(service, "qrSecret", QR_SECRET);

        String anonymousId = UUID.randomUUID().toString();
        String token = Jwts.builder()
                .setSubject(anonymousId)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + 60000))
                .signWith(Keys.hmacShaKeyFor(QR_SECRET.getBytes()), SignatureAlgorithm.HS256)
                .compact();

        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.get("user:status:" + anonymousId)).thenReturn("ACTIVE");

        QrValidationService.ValidationResult result = service.validateToken(token);

        assertTrue(result.valid());
    }

    @Test
    @Tag("unit")
    void validateToken_ShouldReturnRedForContagiedUser() {
        QrValidationService service = new QrValidationService(redisTemplate);
        ReflectionTestUtils.setField(service, "qrSecret", QR_SECRET);

        String anonymousId = UUID.randomUUID().toString();
        String token = Jwts.builder()
                .setSubject(anonymousId)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + 60000))
                .signWith(Keys.hmacShaKeyFor(QR_SECRET.getBytes()), SignatureAlgorithm.HS256)
                .compact();

        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.get("user:status:" + anonymousId)).thenReturn("CONTAGIED");

        QrValidationService.ValidationResult result = service.validateToken(token);

        assertFalse(result.valid());
    }
}
