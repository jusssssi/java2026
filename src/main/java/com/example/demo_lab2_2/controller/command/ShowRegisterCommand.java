package com.example.demo_lab2_2.controller.command;

import com.example.demo_lab2_2.exception.CustomServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ShowRegisterCommand implements Command {
    private static final Logger logger = LogManager.getLogger(ShowRegisterCommand.class);

    @Override
    public String execute(HttpServletRequest request, HttpServletResponse response) throws CustomServletException {
        logger.info("Показ формы регистрации");
        return "/pages/register.jsp";
    }
}