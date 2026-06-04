package com.example.demo_lab2_2.controller.command;

import com.example.demo_lab2_2.exception.CustomServletException;
import com.example.demo_lab2_2.model.User;
import com.example.demo_lab2_2.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class DeleteUserCommand implements Command {
    private static final Logger logger = LogManager.getLogger(DeleteUserCommand.class);
    private final UserService userService;

    public DeleteUserCommand() {
        this.userService = new UserService();
    }

    @Override
    public String execute(HttpServletRequest request, HttpServletResponse response) throws CustomServletException {
        logger.info("Удаление пользователя");

        HttpSession session = request.getSession();
        User currentUser = (User) session.getAttribute("user");

        // Проверка прав администратора
        if (currentUser == null || !"ADMIN".equals(currentUser.getRole())) {
            logger.warn("Доступ запрещен. Пользователь {} не является администратором",
                    currentUser != null ? currentUser.getUsername() : "не авторизован");
            request.setAttribute("error", "Доступ запрещен. Требуются права администратора.");
            return "/pages/login.jsp";
        }

        String userIdParam = request.getParameter("id");
        if (userIdParam == null || userIdParam.isEmpty()) {
            request.setAttribute("error", "ID пользователя не указан");
            return "redirect:" + request.getContextPath() + "/auth/showUsers";
        }

        try {
            int userId = Integer.parseInt(userIdParam);

            // Нельзя удалить самого себя
            if (userId == currentUser.getId()) {
                request.setAttribute("error", "Нельзя удалить свой собственный аккаунт");
                return "redirect:" + request.getContextPath() + "/auth/showUsers";
            }

            User userToDelete = userService.findById(userId);
            if (userToDelete == null) {
                request.setAttribute("error", "Пользователь не найден");
                return "redirect:" + request.getContextPath() + "/auth/showUsers";
            }

            if (userService.deleteUser(userId)) {
                logger.info("Администратор {} удалил пользователя {}",
                        currentUser.getUsername(), userToDelete.getUsername());
                request.setAttribute("message", "Пользователь " + userToDelete.getUsername() + " успешно удален");
            } else {
                request.setAttribute("error", "Ошибка при удалении пользователя");
            }

        } catch (NumberFormatException e) {
            logger.error("Неверный формат ID: {}", userIdParam);
            request.setAttribute("error", "Неверный формат ID пользователя");
        }

        return "redirect:" + request.getContextPath() + "/auth/showUsers";
    }
}