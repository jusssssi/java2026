package com.example.demo_lab2_2.controller.command;

import com.example.demo_lab2_2.exception.CustomServletException;
import com.example.demo_lab2_2.model.User;
import com.example.demo_lab2_2.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.List;

public class ShowUsersCommand implements Command {
    private static final Logger logger = LogManager.getLogger(ShowUsersCommand.class);
    private final UserService userService;

    public ShowUsersCommand() {
        this.userService = new UserService();
    }

    @Override
    public String execute(HttpServletRequest request, HttpServletResponse response) throws CustomServletException {
        logger.info("Показ списка пользователей");

        HttpSession session = request.getSession();
        User currentUser = (User) session.getAttribute("user");

        // Проверка прав администратора
        if (currentUser == null || !"ADMIN".equals(currentUser.getRole())) {
            logger.warn("Доступ запрещен. Пользователь {} не является администратором",
                    currentUser != null ? currentUser.getUsername() : "не авторизован");
            request.setAttribute("error", "Доступ запрещен. Требуются права администратора.");
            return "/pages/login.jsp";
        }

        List<User> users = userService.findAllUsers();
        request.setAttribute("users", users);
        return "/pages/admin/users.jsp";
    }
}