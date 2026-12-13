package com.example.sms;

import com.example.sms.security.JwtService;
import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class JwtServiceTest {

    private final JwtService jwtService =
            new JwtService("this-is-a-test-secret-key-with-more-than-32-bytes", 60_000);

    @Test
    void tokenContainsTheUsername() {
        String token = jwtService.generateToken("admin", "ADMIN");
        assertEquals("admin", jwtService.extractUsername(token));
    }

    @Test
    void tamperedTokenIsRejected() {
        String token = jwtService.generateToken("admin", "ADMIN");
        assertThrows(JwtException.class, () -> jwtService.extractUsername(token + "x"));
    }

    @Test
    void expiredTokenIsRejected() {
        JwtService shortLived = new JwtService("this-is-a-test-secret-key-with-more-than-32-bytes", -1000);
        String token = shortLived.generateToken("admin", "ADMIN");
        assertThrows(JwtException.class, () -> shortLived.extractUsername(token));
    }
}
