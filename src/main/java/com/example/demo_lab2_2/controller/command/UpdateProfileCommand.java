package com.example.demo_lab2_2.controller.command;

import com.example.demo_lab2_2.exception.CustomServletException;
import com.example.demo_lab2_2.model.User;
import com.example.demo_lab2_2.service.UserService;
import com.example.demo_lab2_2.service.ValidationResult;
import com.example.demo_lab2_2.service.ValidationService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class UpdateProfileCommand implements Command {
    private static final Logger logger = LogManager.getLogger(UpdateProfileCommand.class);
    private final UserService userService;

    public UpdateProfileCommand() {
        this.userService = new UserService();
    }

    @Override
    public String execute(HttpServletRequest request, HttpServletResponse response) throws CustomServletException {
        logger.info("Обновление профиля пользователя");

        HttpSession session = request.getSession();
        User sessionUser = (User) session.getAttribute("user");

        if (sessionUser == null) {
            return "redirect:" + request.getContextPath() + "/auth/showLogin";
        }

        String firstName = request.getParameter("firstName");
        String lastName = request.getParameter("lastName");
        String phone = request.getParameter("phone");

        boolean hasError = false;

        // Валидация имени
        ValidationResult firstNameResult = ValidationService.validateName(firstName, "firstName");
        if (!firstNameResult.isValid()) {
            request.setAttribute("firstNameError", firstNameResult.getMessage());
            hasError = true;
        }

        // Валидация фамилии
        ValidationResult lastNameResult = ValidationService.validateName(lastName, "lastName");
        if (!lastNameResult.isValid()) {
            request.setAttribute("lastNameError", lastNameResult.getMessage());
            hasError = true;
        }

        // Валидация телефона
        ValidationResult phoneResult = ValidationService.validatePhone(phone);
        if (!phoneResult.isValid()) {
            request.setAttribute("phoneError", phoneResult.getMessage());
            hasError = true;
        }

        if (hasError) {
            request.setAttribute("user", sessionUser);
            request.setAttribute("firstName", firstName);
            request.setAttribute("lastName", lastName);
            request.setAttribute("phone", phone);
            return "/pages/profile.jsp";
        }

        try {
            User user = userService.findById(sessionUser.getId());
            user.setFirstName(firstName);
            user.setLastName(lastName);
            user.setPhone(phone);

            if (userService.updateUser(user)) {
                logger.info("Профиль пользователя {} обновлен", user.getUsername());

                // Обновляем данные в сессии
                session.setAttribute("user", user);
                session.setAttribute("username", user.getUsername());

                request.setAttribute("message", "Профиль успешно обновлен!");
            } else {
                request.setAttribute("error", "Ошибка при обновлении профиля");
            }

        } catch (Exception e) {
            logger.error("Ошибка при обновлении профиля", e);
            request.setAttribute("error", "Ошибка сервера");
        }

        request.setAttribute("user", sessionUser);
        return "/pages/profile.jsp";
    }
}