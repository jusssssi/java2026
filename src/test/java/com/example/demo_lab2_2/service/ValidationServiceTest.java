package com.example.demo_lab2_2.service;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ValidationServiceTest {

    @Test
    void testValidateUsername() {
        assertTrue(ValidationService.validateUsername("john_doe").isValid());
        assertFalse(ValidationService.validateUsername("ab").isValid());
        assertFalse(ValidationService.validateUsername("").isValid());
        assertFalse(ValidationService.validateUsername("user@name").isValid());
    }

    @Test
    void testValidateEmail() {
        assertTrue(ValidationService.validateEmail("test@example.com").isValid());
        assertFalse(ValidationService.validateEmail("invalid").isValid());
        assertFalse(ValidationService.validateEmail("").isValid());
    }

    @Test
    void testValidatePassword() {
        assertTrue(ValidationService.validatePassword("password123").isValid());
        assertFalse(ValidationService.validatePassword("12345").isValid());
        assertFalse(ValidationService.validatePassword("").isValid());
    }

    @Test
    void testValidatePhone() {
        assertTrue(ValidationService.validatePhone("+375291234567").isValid());
        assertTrue(ValidationService.validatePhone("").isValid());
        assertFalse(ValidationService.validatePhone("abc").isValid());
    }
}