package com.example.demo_lab2_2.controller.commands;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class CommandFactory {
    private static final Logger logger = LogManager.getLogger(CommandFactory.class);

    public static Command getCommand(String action) {
        logger.debug("Получение команды для action: {}", action);

        if (action == null || action.isEmpty()) {
            return new ShowRegisterCommand();
        }

        switch (action) {
            case "showRegister":
                return new ShowRegisterCommand();
            case "register":
                return new RegisterCommand();
            case "showLogin":
                return new ShowLoginCommand();
            case "login":
                return new LoginCommand();
            case "logout":
                return new LogoutCommand();
            default:
                return new ShowRegisterCommand();
        }
    }
}