package com.example.demo_lab2_2.controller.command;

import com.example.demo_lab2_2.exception.CustomServletException;
import com.example.demo_lab2_2.model.User;
import com.example.demo_lab2_2.service.EmailService;
import com.example.demo_lab2_2.service.UserService;
import com.example.demo_lab2_2.service.ValidationResult;
import com.example.demo_lab2_2.service.ValidationService;
import com.example.demo_lab2_2.util.PasswordEncoder;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.UUID;

public class RegisterCommand implements Command {
    private static final Logger logger = LogManager.getLogger(RegisterCommand.class);

    private final UserService userService;

    public RegisterCommand() {
        this.userService = new UserService();
    }

    @Override
    public String execute(HttpServletRequest request, HttpServletResponse response) throws CustomServletException {
        logger.info("Обработка регистрации нового пользователя");

        String username = request.getParameter("username");
        String email = request.getParameter("email");
        String password = request.getParameter("password");
        String confirmPassword = request.getParameter("confirmPassword");
        String firstName = request.getParameter("firstName");
        String lastName = request.getParameter("lastName");
        String phone = request.getParameter("phone");

        boolean hasError = false;

        // Валидация username
        ValidationResult usernameResult = ValidationService.validateUsername(username);
        if (!usernameResult.isValid()) {
            request.setAttribute("usernameError", usernameResult.getMessage());
            hasError = true;
        }

        // Валидация email
        ValidationResult emailResult = ValidationService.validateEmail(email);
        if (!emailResult.isValid()) {
            request.setAttribute("emailError", emailResult.getMessage());
            hasError = true;
        }

        // Валидация пароля
        ValidationResult passwordResult = ValidationService.validatePassword(password);
        if (!passwordResult.isValid()) {
            request.setAttribute("passwordError", passwordResult.getMessage());
            hasError = true;
        }

        // Проверка совпадения паролей
        if (password != null && confirmPassword != null && !password.equals(confirmPassword)) {
            request.setAttribute("confirmPasswordError", "Пароли не совпадают");
            hasError = true;
        }

        // Валидация телефона
        ValidationResult phoneResult = ValidationService.validatePhone(phone);
        if (!phoneResult.isValid()) {
            request.setAttribute("phoneError", phoneResult.getMessage());
            hasError = true;
        }

        if (hasError) {
            preserveFormData(request, username, email, firstName, lastName, phone);
            return "/pages/register.jsp";
        }

        try {
            if (userService.findByUsername(username) != null) {
                request.setAttribute("error", "Пользователь с таким именем уже существует");
                preserveFormData(request, username, email, firstName, lastName, phone);
                return "/pages/register.jsp";
            }

            if (userService.findByEmail(email) != null) {
                request.setAttribute("error", "Пользователь с таким email уже существует");
                preserveFormData(request, username, email, firstName, lastName, phone);
                return "/pages/register.jsp";
            }

            User user = new User();
            user.setUsername(username);
            user.setEmail(email);
            user.setPassword(PasswordEncoder.hashPassword(password));
            user.setFirstName(firstName);
            user.setLastName(lastName);
            user.setPhone(phone);
            user.setRole("USER");
            user.setVerified(false);

            if (userService.createUser(user)) {
                logger.info("Пользователь {} зарегистрирован", username);

                // Генерация токена для подтверждения
                String verificationToken = UUID.randomUUID().toString();
                Timestamp expiry = Timestamp.valueOf(LocalDateTime.now().plusHours(24));

                userService.updateVerificationToken(user.getId(), verificationToken, expiry);

                // Отправка письма с подтверждением на email
                EmailService.sendVerificationEmail(email, username, verificationToken);

                request.setAttribute("message", "Регистрация успешна! На вашу почту отправлено письмо с ссылкой для подтверждения.");
                return "/pages/login.jsp";
            } else {
                request.setAttribute("error", "Ошибка при регистрации. Попробуйте позже.");
                preserveFormData(request, username, email, firstName, lastName, phone);
                return "/pages/register.jsp";
            }
        } catch (Exception e) {
            logger.error("Ошибка при регистрации", e);
            request.setAttribute("error", "Ошибка сервера. Попробуйте позже.");
            preserveFormData(request, username, email, firstName, lastName, phone);
            return "/pages/register.jsp";
        }
    }

    private void preserveFormData(HttpServletRequest request, String username, String email,
                                  String firstName, String lastName, String phone) {
        request.setAttribute("username", username);
        request.setAttribute("email", email);
        request.setAttribute("firstName", firstName);
        request.setAttribute("lastName", lastName);
        request.setAttribute("phone", phone);
    }
}