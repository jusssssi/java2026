package com.example.demo_lab2_2.filter;

import com.example.demo_lab2_2.model.User;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

/**
 * Фильтр проверки прав доступа
 */
@WebFilter("/auth/*")
public class SecurityFilter implements Filter {

    private static final Logger logger = LogManager.getLogger(SecurityFilter.class);

    // Страницы, доступные без авторизации
    private static final List<String> PUBLIC_PAGES = Arrays.asList(
            "showLogin", "showRegister", "login", "register", "verify", "resendVerification"
    );

    // Страницы, доступные только администратору
    private static final List<String> ADMIN_PAGES = Arrays.asList(
            "showUsers", "deleteUser"
    );

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        logger.info("SecurityFilter инициализирован");
        logger.info("Публичные страницы: {}", PUBLIC_PAGES);
        logger.info("Админские страницы: {}", ADMIN_PAGES);
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        String pathInfo = httpRequest.getPathInfo();
        String action = parseAction(pathInfo);

        HttpSession session = httpRequest.getSession(false);
        User currentUser = (session != null) ? (User) session.getAttribute("user") : null;

        logger.debug("SecurityFilter: action={}, user={}", action,
                currentUser != null ? currentUser.getUsername() : "anonymous");

        // Публичные страницы - доступны всем
        if (PUBLIC_PAGES.contains(action)) {
            logger.debug("Публичная страница: {}", action);
            chain.doFilter(request, response);
            return;
        }

        // Проверка авторизации для остальных страниц
        if (currentUser == null) {
            logger.warn("Неавторизованный доступ к {} -> перенаправление на логин", action);
            httpResponse.sendRedirect(httpRequest.getContextPath() + "/auth/showLogin");
            return;
        }

        // Проверка прав администратора
        if (ADMIN_PAGES.contains(action)) {
            if (!"ADMIN".equals(currentUser.getRole())) {
                logger.warn("Пользователь {} пытался получить доступ к админской странице {}",
                        currentUser.getUsername(), action);
                httpResponse.sendError(HttpServletResponse.SC_FORBIDDEN, "Доступ запрещён");
                return;
            }
            logger.debug("Админский доступ разрешён для {}", currentUser.getUsername());
        }

        chain.doFilter(request, response);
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

    @Override
    public void destroy() {
        logger.info("SecurityFilter уничтожен");
    }
}