package com.example.demo_lab2_2.controller.command;

import com.example.demo_lab2_2.exception.CustomServletException;
import com.example.demo_lab2_2.model.User;
import com.example.demo_lab2_2.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.sql.Timestamp;
import java.time.LocalDateTime;

public class VerifyCommand implements Command {
    private static final Logger logger = LogManager.getLogger(VerifyCommand.class);
    private final UserService userService;

    public VerifyCommand() {
        this.userService = new UserService();
    }

    @Override
    public String execute(HttpServletRequest request, HttpServletResponse response) throws CustomServletException {
        String token = request.getParameter("token");

        logger.info("Попытка подтверждения с токеном: {}", token);

        if (token == null || token.isEmpty()) {
            request.setAttribute("error", "Неверная ссылка подтверждения");
            return "/pages/login.jsp";
        }

        try {
            User user = userService.findByVerificationToken(token);

            if (user == null) {
                logger.warn("Токен не найден: {}", token);
                request.setAttribute("error", "Неверный токен подтверждения");
                return "/pages/login.jsp";
            }

            logger.info("Найден пользователь: {} (verified={})", user.getUsername(), user.isVerified());

            // Проверка срока действия токена
            if (user.getTokenExpiry() == null || user.getTokenExpiry().before(Timestamp.valueOf(LocalDateTime.now()))) {
                logger.warn("Токен истек для пользователя: {}", user.getUsername());
                request.setAttribute("error", "Срок действия ссылки истек. Запросите новое подтверждение.");
                return "/pages/login.jsp";
            }

            // Подтверждение пользователя
            if (userService.verifyUser(user.getId())) {
                logger.info("Пользователь {} успешно подтвердил email", user.getUsername());
                request.setAttribute("message", "Email успешно подтвержден! Теперь вы можете войти.");
            } else {
                logger.error("Ошибка при подтверждении пользователя: {}", user.getUsername());
                request.setAttribute("error", "Ошибка при подтверждении email");
            }

        } catch (Exception e) {
            logger.error("Ошибка при подтверждении", e);
            request.setAttribute("error", "Ошибка сервера: " + e.getMessage());
        }

        return "/pages/login.jsp";
    }
}