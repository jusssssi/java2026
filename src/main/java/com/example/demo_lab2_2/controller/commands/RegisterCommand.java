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

public class RegisterCommand implements Command {
    private static final Logger logger = LogManager.getLogger(RegisterCommand.class);
    private UserDAO userDAO = new UserDAO();

    @Override
    public void execute(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        logger.info("Обработка регистрации нового пользователя");

        // Получаем данные из формы
        String username = request.getParameter("username");
        String email = request.getParameter("email");
        String password = request.getParameter("password");
        String confirmPassword = request.getParameter("confirmPassword");
        String firstName = request.getParameter("firstName");
        String lastName = request.getParameter("lastName");
        String phone = request.getParameter("phone");

        // Валидация
        if (!validateRegistration(request, username, email, password, confirmPassword)) {
            request.getRequestDispatcher("/pages/register.jsp").forward(request, response);
            return;
        }

        // Проверка уникальности
        if (userDAO.findByUsername(username) != null) {
            request.setAttribute("error", "Пользователь с таким именем уже существует");
            request.getRequestDispatcher("/pages/register.jsp").forward(request, response);
            return;
        }

        if (userDAO.findByEmail(email) != null) {
            request.setAttribute("error", "Пользователь с таким email уже существует");
            request.getRequestDispatcher("/pages/register.jsp").forward(request, response);
            return;
        }

        // Создаем пользователя
        User user = new User(username, email, PasswordUtils.hashPassword(password),
                firstName, lastName, phone);

        if (userDAO.createUser(user)) {
            logger.info("Пользователь {} успешно зарегистрирован", username);

            // Автоматический вход после регистрации
            HttpSession session = request.getSession();
            session.setAttribute("user", user);
            session.setAttribute("userId", user.getId());
            session.setAttribute("username", user.getUsername());

            response.sendRedirect(request.getContextPath() + "/");
        } else {
            request.setAttribute("error", "Ошибка при регистрации. Попробуйте позже.");
            request.getRequestDispatcher("/pages/register.jsp").forward(request, response);
        }
    }

    private boolean validateRegistration(HttpServletRequest request,
                                         String username, String email,
                                         String password, String confirmPassword) {

        boolean isValid = true;

        if (username == null || username.trim().length() < 3) {
            request.setAttribute("usernameError", "Имя пользователя должно содержать минимум 3 символа");
            isValid = false;
        }

        if (email == null || !email.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
            request.setAttribute("emailError", "Введите корректный email");
            isValid = false;
        }

        if (password == null || password.length() < 6) {
            request.setAttribute("passwordError", "Пароль должен содержать минимум 6 символов");
            isValid = false;
        }

        if (!password.equals(confirmPassword)) {
            request.setAttribute("confirmPasswordError", "Пароли не совпадают");
            isValid = false;
        }

        // Сохраняем введенные данные для повторного отображения
        if (!isValid) {
            request.setAttribute("username", username);
            request.setAttribute("email", email);
            request.setAttribute("firstName", request.getParameter("firstName"));
            request.setAttribute("lastName", request.getParameter("lastName"));
            request.setAttribute("phone", request.getParameter("phone"));
        }

        return isValid;
    }
}