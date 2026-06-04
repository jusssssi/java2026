package com.example.demo_lab2_2.util;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CookieUtilTest {

    @Test
    void testConstants() {
        assertEquals("userTheme", CookieUtil.COOKIE_THEME);
        assertEquals("userLocale", CookieUtil.COOKIE_LOCALE);
        assertEquals("rememberMe", CookieUtil.COOKIE_REMEMBER_ME);
        assertEquals("lastUsername", CookieUtil.COOKIE_LAST_USERNAME);
    }
}