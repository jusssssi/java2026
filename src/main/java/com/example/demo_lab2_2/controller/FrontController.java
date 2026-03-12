package com.example.demo_lab2_2.controller;

import com.example.demo_lab2_2.controller.commands.Command;
import com.example.demo_lab2_2.controller.commands.CommandFactory;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import java.io.IOException;

@WebServlet("/auth/*")
public class FrontController extends HttpServlet {
    private static final Logger logger = LogManager.getLogger(FrontController.class);

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        processRequest(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        processRequest(request, response);
    }

    private void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String pathInfo = request.getPathInfo();
        String action = parseAction(pathInfo);

        logger.info("FrontController: получен запрос, action={}", action);

        Command command = CommandFactory.getCommand(action);
        command.execute(request, response);
    }

    private String parseAction(String pathInfo) {
        if (pathInfo == null || pathInfo.equals("/")) {
            return "showRegister";
        }

        // Убираем первый слеш
        String action = pathInfo.substring(1);

        // Если есть дополнительные слэши, берем только первую часть
        if (action.contains("/")) {
            action = action.substring(0, action.indexOf("/"));
        }

        return action;
    }
}