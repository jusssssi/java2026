package com.example.demo_lab2_2.filter;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;

/**
 * Фильтр для логирования всех запросов
 */
@WebFilter("/*")
public class LoggingFilter implements Filter {

    private static final Logger logger = LogManager.getLogger(LoggingFilter.class);

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        logger.info("LoggingFilter инициализирован");
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest httpRequest = (HttpServletRequest) request;

        String method = httpRequest.getMethod();
        String uri = httpRequest.getRequestURI();
        String queryString = httpRequest.getQueryString();
        String remoteAddr = httpRequest.getRemoteAddr();
        String userAgent = httpRequest.getHeader("User-Agent");

        long startTime = System.currentTimeMillis();

        logger.info("📥 ЗАПРОС: {} {} {} | IP: {} | UA: {}",
                method, uri,
                queryString != null ? "?" + queryString : "",
                remoteAddr,
                userAgent != null ? userAgent.substring(0, Math.min(50, userAgent.length())) : "unknown");

        try {
            chain.doFilter(request, response);
        } finally {
            long duration = System.currentTimeMillis() - startTime;
            logger.info("📤 ОТВЕТ: {} {} | Время: {}ms", method, uri, duration);
        }
    }

    @Override
    public void destroy() {
        logger.info("LoggingFilter уничтожен");
    }
}