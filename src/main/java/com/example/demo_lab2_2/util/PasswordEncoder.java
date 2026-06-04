package com.example.demo_lab2_2.util;

import org.mindrot.jbcrypt.BCrypt;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;

public class PasswordEncoder {
    private static final int BCRYPT_LOG_ROUNDS = 10;

    // BCrypt хеширование
    public static String hashPassword(String password) {
        return BCrypt.hashpw(password, BCrypt.gensalt(BCRYPT_LOG_ROUNDS));
    }

    // Проверка пароля с поддержкой SHA-256 (для старых пользователей)
    public static boolean checkPassword(String password, String hashedPassword) {
        // Сначала пробуем BCrypt
        if (hashedPassword.startsWith("$2a$") || hashedPassword.startsWith("$2b$")) {
            return BCrypt.checkpw(password, hashedPassword);
        }
        // Если не BCrypt, пробуем SHA-256 (старый формат)
        String sha256Hash = hashPasswordSHA256(password);
        return sha256Hash.equals(hashedPassword);
    }

    // SHA-256 для обратной совместимости (СДЕЛАТЬ ПУБЛИЧНЫМ для тестов)
    public static String hashPasswordSHA256(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(password.getBytes());
            return Base64.getEncoder().encodeToString(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Ошибка хеширования пароля", e);
        }
    }
}