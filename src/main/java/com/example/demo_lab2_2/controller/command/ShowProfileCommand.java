package com.example.demo_lab2_2.controller.command;

import com.example.demo_lab2_2.exception.CustomServletException;
import com.example.demo_lab2_2.model.User;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ShowProfileCommand implements Command {
    private static final Logger logger = LogManager.getLogger(ShowProfileCommand.class);

    @Override
    public String execute(HttpServletRequest request, HttpServletResponse response) throws CustomServletException {
        logger.info("Показ профиля пользователя");

        HttpSession session = request.getSession();
        User user = (User) session.getAttribute("user");

        if (user == null) {
            logger.warn("Попытка доступа к профилю без авторизации");
            return "redirect:" + request.getContextPath() + "/auth/showLogin";
        }

        request.setAttribute("user", user);
        return "/pages/profile.jsp";
    }
}