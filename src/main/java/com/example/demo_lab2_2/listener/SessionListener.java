package com.example.demo_lab2_2.listener;

import com.example.demo_lab2_2.model.User;
import jakarta.servlet.annotation.WebListener;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.HttpSessionEvent;
import jakarta.servlet.http.HttpSessionListener;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.atomic.AtomicInteger;

@WebListener
public class SessionListener implements HttpSessionListener {

    private static final Logger logger = LogManager.getLogger(SessionListener.class);

    // Счётчик активных сессий
    private static final AtomicInteger activeSessions = new AtomicInteger(0);

    @Override
    public void sessionCreated(HttpSessionEvent se) {
        HttpSession session = se.getSession();
        int activeCount = activeSessions.incrementAndGet();

        logger.info("🟢 СЕССИЯ СОЗДАНА: ID={}, Время создания={}, Активных сессий={}",
                session.getId(),
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")),
                activeCount);

        // Устанавливаем таймаут сессии (30 минут)
        session.setMaxInactiveInterval(30 * 60);

        // Сохраняем время создания сессии
        session.setAttribute("sessionCreated", LocalDateTime.now());
    }

    @Override
    public void sessionDestroyed(HttpSessionEvent se) {
        HttpSession session = se.getSession();
        int activeCount = activeSessions.decrementAndGet();

        User user = (User) session.getAttribute("user");
        String username = (user != null) ? user.getUsername() : "anonymous";

        logger.info("🔴 СЕССИЯ УНИЧТОЖЕНА: ID={}, Пользователь={}, Активных сессий={}",
                session.getId(),
                username,
                activeCount);

        // Логируем время жизни сессии
        LocalDateTime created = (LocalDateTime) session.getAttribute("sessionCreated");
        if (created != null) {
            logger.info("   Время жизни сессии: {} минут",
                    java.time.Duration.between(created, LocalDateTime.now()).toMinutes());
        }
    }

    /**
     * Получить количество активных сессий (для отображения в админке)
     */
    public static int getActiveSessionsCount() {
        return activeSessions.get();
    }
}