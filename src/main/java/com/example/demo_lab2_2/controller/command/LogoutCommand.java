package com.example.demo_lab2_2.controller.command;

import com.example.demo_lab2_2.exception.CustomServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class LogoutCommand implements Command {
    private static final Logger logger = LogManager.getLogger(LogoutCommand.class);
    private static final String ATTR_USERNAME = "username";

    @Override
    public String execute(HttpServletRequest request, HttpServletResponse response) throws CustomServletException {
        HttpSession session = request.getSession(false);
        if (session != null) {
            String username = (String) session.getAttribute("username");

            // Логируем выход
            logger.info("👋 ПОЛЬЗОВАТЕЛЬ ВЫШЕЛ: username={}, время={}",
                    username,
                    new java.util.Date());

            session.invalidate();
        }

        return "redirect:" + request.getContextPath() + "/";
    }
}