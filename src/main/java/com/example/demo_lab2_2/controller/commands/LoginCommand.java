package com.example.demo_lab2_2.controller.commands;

import com.example.demo_lab2_2.model.User;
import com.example.demo_lab2_2.model.UserDAO;
import com.example.demo_lab2_2.util.PasswordUtils;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import java.io.IOException;

public class LoginCommand implements Command {
    private static final Logger logger = LogManager.getLogger(LoginCommand.class);
    private UserDAO userDAO = new UserDAO();

    @Override
    public void execute(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        logger.info("Обработка входа пользователя");

        String username = request.getParameter("username");
        String password = request.getParameter("password");

        if (username == null || password == null || username.trim().isEmpty()) {
            request.setAttribute("error", "Введите имя пользователя и пароль");
            request.getRequestDispatcher("/pages/login.jsp").forward(request, response);
            return;
        }

        User user = userDAO.findByUsername(username);

        if (user != null && PasswordUtils.checkPassword(password, user.getPassword())) {
            logger.info("Пользователь {} успешно вошел", username);

            HttpSession session = request.getSession();
            session.setAttribute("user", user);
            session.setAttribute("userId", user.getId());
            session.setAttribute("username", user.getUsername());
            session.setAttribute("userRole", user.getRole());

            response.sendRedirect(request.getContextPath() + "/");
        } else {
            logger.warn("Неудачная попытка входа для пользователя {}", username);
            request.setAttribute("error", "Неверное имя пользователя или пароль");
            request.setAttribute("username", username);
            request.getRequestDispatcher("/pages/login.jsp").forward(request, response);
        }
    }
}