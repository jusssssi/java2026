package com.example.demo_lab2_2.controller.commands;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import java.io.IOException;

public class ShowRegisterCommand implements Command {
    private static final Logger logger = LogManager.getLogger(ShowRegisterCommand.class);

    @Override
    public void execute(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        logger.info("Показ формы регистрации");
        request.getRequestDispatcher("/pages/register.jsp").forward(request, response);
    }
}