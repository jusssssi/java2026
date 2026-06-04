package com.example.demo_lab2_2.controller.command;

import com.example.demo_lab2_2.exception.CustomServletException;
import com.example.demo_lab2_2.model.User;
import com.example.demo_lab2_2.service.UserService;
import com.example.demo_lab2_2.util.PasswordEncoder;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class LoginCommand implements Command {
    private static final Logger logger = LogManager.getLogger(LoginCommand.class);
    private static final String PARAM_USERNAME = "username";
    private static final String PARAM_PASSWORD = "password";
    private static final String ATTR_ERROR = "error";

    private final UserService userService;

    public LoginCommand() {
        this.userService = new UserService();
    }

    @Override
    public String execute(HttpServletRequest request, HttpServletResponse response) throws CustomServletException {
        logger.info("Обработка входа пользователя");

        String username = request.getParameter(PARAM_USERNAME);
        String password = request.getParameter(PARAM_PASSWORD);

        // Базовая валидация
        if (username == null || username.trim().isEmpty()) {
            request.setAttribute(ATTR_ERROR, "Введите имя пользователя");
            return "/pages/login.jsp";
        }

        if (password == null || password.isEmpty()) {
            request.setAttribute(ATTR_ERROR, "Введите пароль");
            request.setAttribute(PARAM_USERNAME, username);
            return "/pages/login.jsp";
        }

        try {
            User user = userService.findByUsername(username);

            if (user == null) {
                logger.warn("Пользователь {} не найден", username);
                request.setAttribute(ATTR_ERROR, "Пользователь не найден");
                request.setAttribute(PARAM_USERNAME, username);
                return "/pages/login.jsp";
            }

            if (!user.isVerified()) {
                logger.warn("Попытка входа неподтвержденного пользователя: {}", username);
                request.setAttribute("error", "Email не подтвержден. Проверьте почту (включая папку Спам)");
                request.setAttribute("verificationRequired", true);
                request.setAttribute("userEmail", user.getEmail());
                request.setAttribute("userUsername", user.getUsername());
                request.setAttribute(PARAM_USERNAME, username);
                return "/pages/login.jsp";
            }

            if (!PasswordEncoder.checkPassword(password, user.getPassword())) {
                logger.warn("Неверный пароль для пользователя {}", username);
                request.setAttribute(ATTR_ERROR, "Неверный пароль");
                request.setAttribute(PARAM_USERNAME, username);
                return "/pages/login.jsp";
            }

            logger.info("Пользователь {} успешно вошел", username);

            // ОДИН РАЗ создаем сессию
            HttpSession session = request.getSession();
            session.setAttribute("user", user);
            session.setAttribute("userId", user.getId());
            session.setAttribute("username", user.getUsername());
            session.setAttribute("userRole", user.getRole());

            // Логируем действие пользователя
            session.setAttribute("lastLoginTime", new java.util.Date());
            session.setAttribute("lastLoginIp", request.getRemoteAddr());

            logger.info("✅ ПОЛЬЗОВАТЕЛЬ ВОШЁЛ: username={}, IP={}, время={}",
                    user.getUsername(),
                    request.getRemoteAddr(),
                    new java.util.Date());

            return "redirect:" + request.getContextPath() + "/";

        } catch (Exception e) {
            logger.error("Ошибка при входе", e);
            request.setAttribute(ATTR_ERROR, "Ошибка сервера. Попробуйте позже.");
            request.setAttribute(PARAM_USERNAME, username);
            return "/pages/login.jsp";
        }
    }
}