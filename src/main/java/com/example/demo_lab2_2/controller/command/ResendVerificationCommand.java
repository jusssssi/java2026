package com.example.demo_lab2_2.controller.command;

import com.example.demo_lab2_2.exception.CustomServletException;
import com.example.demo_lab2_2.model.User;
import com.example.demo_lab2_2.service.EmailService;
import com.example.demo_lab2_2.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.UUID;

public class ResendVerificationCommand implements Command {
    private static final Logger logger = LogManager.getLogger(ResendVerificationCommand.class);
    private final UserService userService;

    public ResendVerificationCommand() {
        this.userService = new UserService();
    }

    @Override
    public String execute(HttpServletRequest request, HttpServletResponse response) throws CustomServletException {
        logger.info("Повторная отправка письма с подтверждением");

        String email = request.getParameter("email");
        String username = request.getParameter("username");

        if (email == null || email.isEmpty()) {
            request.setAttribute("error", "Email не указан");
            return "/pages/login.jsp";
        }

        try {
            User user = userService.findByEmail(email);

            if (user == null) {
                user = userService.findByUsername(username);
            }

            if (user == null) {
                request.setAttribute("error", "Пользователь не найден");
                return "/pages/login.jsp";
            }

            if (user.isVerified()) {
                request.setAttribute("message", "Email уже подтвержден. Вы можете войти.");
                return "/pages/login.jsp";
            }

            // Генерация нового токена
            String newToken = UUID.randomUUID().toString();
            Timestamp newExpiry = Timestamp.valueOf(LocalDateTime.now().plusHours(24));

            userService.updateVerificationToken(user.getId(), newToken, newExpiry);

            // Отправка письма
            EmailService.sendVerificationEmail(user.getEmail(), user.getUsername(), newToken);

            logger.info("Письмо с подтверждением повторно отправлено на {}", user.getEmail());
            request.setAttribute("message", "Письмо с подтверждением отправлено повторно! Проверьте почту (включая папку Спам).");

        } catch (Exception e) {
            logger.error("Ошибка при повторной отправке письма", e);
            request.setAttribute("error", "Ошибка при отправке письма. Попробуйте позже.");
        }

        return "/pages/login.jsp";
    }
}