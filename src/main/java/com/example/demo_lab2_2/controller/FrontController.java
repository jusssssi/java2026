package com.example.demo_lab2_2.controller;

import com.example.demo_lab2_2.controller.command.Command;
import com.example.demo_lab2_2.controller.command.CommandType;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;

@WebServlet("/auth/*")
@MultipartConfig(
        fileSizeThreshold = 1024 * 1024,
        maxFileSize = 1024 * 1024 * 5,
        maxRequestSize = 1024 * 1024 * 10
)
public class FrontController extends HttpServlet {
    private static final Logger logger = LogManager.getLogger(FrontController.class);

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) {
        processRequest(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) {
        processRequest(request, response);
    }

    private void processRequest(HttpServletRequest request, HttpServletResponse response) {
        try {
            String pathInfo = request.getPathInfo();
            String action = parseAction(pathInfo);

            logger.info("FrontController: получен запрос, action={}", action);

            Command command = CommandType.getCommand(action);
            String result = command.execute(request, response);

            if (result != null && !result.isBlank()) {
                if (result.startsWith("redirect:")) {
                    String redirectUrl = result.substring(9);
                    response.sendRedirect(redirectUrl);
                } else {
                    request.getRequestDispatcher(result).forward(request, response);
                }
            }
        } catch (Exception e) {
            logger.error("Ошибка обработки запроса", e);
            try {
                response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, e.getMessage());
            } catch (IOException ex) {
                logger.error("Не удалось отправить ошибку", ex);
            }
        }
    }

    private String parseAction(String pathInfo) {
        if (pathInfo == null || pathInfo.equals("/")) {
            return "showRegister";
        }

        String action = pathInfo.substring(1);

        if (action.contains("/")) {
            action = action.substring(0, action.indexOf("/"));
        }

        return action;
    }
}