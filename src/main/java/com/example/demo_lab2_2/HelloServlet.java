package com.example.demo_lab2_2;

import java.io.*;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.*;
import jakarta.servlet.annotation.*;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@WebServlet(name = "helloServlet", value = "/hello")  // Оставляем /hello
public class HelloServlet extends HttpServlet {
    private static final Logger logger = LogManager.getLogger(HelloServlet.class);

    public void doGet(HttpServletRequest request, HttpServletResponse response)
            throws IOException, ServletException {
        logger.info("📥 Получен GET запрос на /hello");

        response.setContentType("text/html");
        String strNum = request.getParameter("num");

        // Проверка на наличие параметра
        if (strNum == null || strNum.isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/");
            return;
        }

        try {
            int resNum = 2 * Integer.parseInt(strNum);
            request.setAttribute("result", resNum);
            logger.info("Результат: {} * 2 = {}", strNum, resNum);
            request.getRequestDispatcher("pages/main.jsp").forward(request, response);
        } catch (NumberFormatException e) {
            logger.error("Ошибка парсинга числа: {}", strNum);
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Неверный формат числа");
        }
    }
}