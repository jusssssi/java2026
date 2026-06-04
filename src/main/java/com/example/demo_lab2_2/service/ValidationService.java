package com.example.demo_lab2_2.service;

import java.util.regex.Pattern;

public class ValidationService {

    public static ValidationResult validateUsername(String username) {
        if (username == null || username.trim().isEmpty()) {
            return ValidationResult.failure("username", "Имя пользователя обязательно");
        }
        if (username.length() < 3) {
            return ValidationResult.failure("username", "Имя пользователя должно содержать минимум 3 символа");
        }
        if (username.length() > 50) {
            return ValidationResult.failure("username", "Имя пользователя не может быть длиннее 50 символов");
        }
        // Поддержка русских и английских букв, цифр и подчеркивания
        if (!Pattern.matches("^[a-zA-Zа-яА-Я0-9_]+$", username)) {
            return ValidationResult.failure("username", "Имя пользователя может содержать только буквы (русские/английские), цифры и подчеркивание");
        }
        return ValidationResult.success();
    }

    public static ValidationResult validateEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return ValidationResult.failure("email", "Email обязателен");
        }
        if (email.length() > 100) {
            return ValidationResult.failure("email", "Email не может быть длиннее 100 символов");
        }
        if (!Pattern.matches("^[A-Za-z0-9+_.-]+@(.+)$", email)) {
            return ValidationResult.failure("email", "Введите корректный email");
        }
        return ValidationResult.success();
    }

    public static ValidationResult validatePassword(String password) {
        if (password == null || password.isEmpty()) {
            return ValidationResult.failure("password", "Пароль обязателен");
        }
        if (password.length() < 6) {
            return ValidationResult.failure("password", "Пароль должен содержать минимум 6 символов");
        }
        if (password.length() > 255) {
            return ValidationResult.failure("password", "Пароль не может быть длиннее 255 символов");
        }
        return ValidationResult.success();
    }

    public static ValidationResult validatePhone(String phone) {
        if (phone == null || phone.isEmpty()) {
            return ValidationResult.success();
        }
        if (!Pattern.matches("^\\+?[0-9\\s\\-()]{7,20}$", phone)) {
            return ValidationResult.failure("phone", "Некорректный формат телефона");
        }
        return ValidationResult.success();
    }

    public static ValidationResult validateName(String name, String fieldName) {
        if (name != null && name.length() > 50) {
            String displayName = fieldName.equals("firstName") ? "Имя" : "Фамилия";
            return ValidationResult.failure(fieldName, displayName + " не может быть длиннее 50 символов");
        }
        return ValidationResult.success();
    }

    // Защита от XSS
    public static ValidationResult validateNoXSS(String input, String fieldName) {
        if (input == null || input.isEmpty()) {
            return ValidationResult.success();
        }

        String[] xssPatterns = {
                "<script", "</script>", "javascript:", "onload=", "onerror=",
                "onclick=", "onmouseover=", "onfocus=", "onblur=", "alert(",
                "eval(", "document.", "window.", "location.", "cookie"
        };

        String lowerInput = input.toLowerCase();
        for (String pattern : xssPatterns) {
            if (lowerInput.contains(pattern.toLowerCase())) {
                return ValidationResult.failure(fieldName, "Поле содержит запрещенные символы");
            }
        }

        return ValidationResult.success();
    }
}