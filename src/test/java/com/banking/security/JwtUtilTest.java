package com.banking.security;

import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collections;

import static org.assertj.core.api.Assertions.assertThat;

class JwtUtilTest {

    @Test
    void generateToken_and_validateToken_shouldReturnValidJwt() {
        String secretKey = "BankingApiDemoSecretKeyForJwtValidation123456";
        long expiration = 1_000_000L;
        JwtUtil jwtUtil = new JwtUtil(secretKey, expiration);

        UserDetails userDetails = User.withUsername("alice@example.com")
                .password("password")
                .authorities(Collections.emptyList())
                .build();

        String token = jwtUtil.generateToken(userDetails);

        assertThat(token).isNotBlank();
        assertThat(jwtUtil.extractEmail(token)).isEqualTo("alice@example.com");
        assertThat(jwtUtil.validateToken(token, userDetails)).isTrue();
    }
}
