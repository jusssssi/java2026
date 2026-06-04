package com.example.demo_lab2_2.util;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PasswordUtilTest {

    @Test
    void testDifferentPasswordsGiveDifferentHashes() {
        String hash1 = PasswordEncoder.hashPassword("pass1");
        String hash2 = PasswordEncoder.hashPassword("pass2");

        assertNotEquals(hash1, hash2);
    }

    @Test
    void testSamePasswordDifferentHashes() {
        String hash1 = PasswordEncoder.hashPassword("same");
        String hash2 = PasswordEncoder.hashPassword("same");

        // BCrypt использует соль, поэтому хеши разные
        assertNotEquals(hash1, hash2);

        // Но оба валидны
        assertTrue(PasswordEncoder.checkPassword("same", hash1));
        assertTrue(PasswordEncoder.checkPassword("same", hash2));
    }
}