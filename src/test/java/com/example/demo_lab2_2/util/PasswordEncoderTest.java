package com.example.demo_lab2_2.util;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PasswordEncoderTest {

    @Test
    void testHashAndCheckPassword() {
        String password = "myPassword123";
        String hash = PasswordEncoder.hashPassword(password);

        assertNotNull(hash);
        assertTrue(hash.startsWith("$2a$"));
        assertTrue(PasswordEncoder.checkPassword(password, hash));
        assertFalse(PasswordEncoder.checkPassword("wrong", hash));
    }

    @Test
    void testSHA256Compatibility() {
        String password = "password123";
        String sha256Hash = PasswordEncoder.hashPasswordSHA256(password);

        assertNotNull(sha256Hash);
        assertTrue(PasswordEncoder.checkPassword(password, sha256Hash));
    }
}