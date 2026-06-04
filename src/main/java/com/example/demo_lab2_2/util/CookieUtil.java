package com.example.demo_lab2_2.util;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.Arrays;
import java.util.Optional;

public class CookieUtil {
    private static final Logger logger = LogManager.getLogger(CookieUtil.class);

    // Ключи для cookie
    public static final String COOKIE_THEME = "userTheme";
    public static final String COOKIE_LOCALE = "userLocale";
    public static final String COOKIE_REMEMBER_ME = "rememberMe";
    public static final String COOKIE_LAST_USERNAME = "lastUsername";

    public static void addCookie(HttpServletResponse response, String name, String value, int maxAgeSeconds) {
        Cookie cookie = new Cookie(name, value);
        cookie.setMaxAge(maxAgeSeconds);
        cookie.setPath("/");
        cookie.setHttpOnly(true);
        response.addCookie(cookie);
        logger.debug("Cookie добавлен: {}={}, maxAge={}", name, value, maxAgeSeconds);
    }

    public static Optional<String> getCookieValue(HttpServletRequest request, String name) {
        if (request.getCookies() == null) {
            return Optional.empty();
        }
        return Arrays.stream(request.getCookies())
                .filter(cookie -> name.equals(cookie.getName()))
                .map(Cookie::getValue)
                .findFirst();
    }

    public static void deleteCookie(HttpServletResponse response, String name) {
        Cookie cookie = new Cookie(name, "");
        cookie.setMaxAge(0);
        cookie.setPath("/");
        response.addCookie(cookie);
        logger.debug("Cookie удален: {}", name);
    }

    public static void saveRememberMe(HttpServletResponse response, String username, String token) {
        addCookie(response, COOKIE_REMEMBER_ME, username + ":" + token, 30 * 24 * 60 * 60);
        addCookie(response, COOKIE_LAST_USERNAME, username, 30 * 24 * 60 * 60);
    }

    public static void clearRememberMe(HttpServletResponse response) {
        deleteCookie(response, COOKIE_REMEMBER_ME);
    }

    public static Optional<String> getRememberedUsername(HttpServletRequest request) {
        return getCookieValue(request, COOKIE_LAST_USERNAME);
    }
}