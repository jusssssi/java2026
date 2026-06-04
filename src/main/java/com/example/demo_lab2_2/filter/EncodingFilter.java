package com.example.demo_lab2_2.filter;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;

/**
 * Фильтр для установки кодировки UTF-8
 */
@WebFilter("/*")
public class EncodingFilter implements Filter {

    private static final Logger logger = LogManager.getLogger(EncodingFilter.class);
    private static final String ENCODING = "UTF-8";

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        logger.info("EncodingFilter инициализирован, кодировка: {}", ENCODING);
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        // Устанавливаем кодировку для запроса
        httpRequest.setCharacterEncoding(ENCODING);

        // Устанавливаем кодировку для ответа
        httpResponse.setCharacterEncoding(ENCODING);
        httpResponse.setContentType("text/html; charset=" + ENCODING);

        logger.debug("Установлена кодировка {} для URI: {}", ENCODING, httpRequest.getRequestURI());

        chain.doFilter(httpRequest, httpResponse);
    }

    @Override
    public void destroy() {
        logger.info("EncodingFilter уничтожен");
    }
}