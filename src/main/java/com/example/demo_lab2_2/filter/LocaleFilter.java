package com.example.demo_lab2_2.filter;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.util.Locale;

@WebFilter("/*")
public class LocaleFilter implements Filter {
    private static final Logger logger = LogManager.getLogger(LocaleFilter.class);
    private static final String LOCALE_ATTR = "locale";
    private static final String LOCALE_COOKIE = "userLocale";

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        logger.info("LocaleFilter инициализирован");
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;
        HttpSession session = httpRequest.getSession(false);

        String langParam = httpRequest.getParameter("lang");

        if (langParam != null) {
            // Смена языка через параметр запроса
            Locale locale = switch (langParam) {
                case "en" -> new Locale("en", "US");
                case "be" -> new Locale("be", "BY");
                default -> new Locale("ru", "RU");
            };

            if (session != null) {
                session.setAttribute(LOCALE_ATTR, locale);
            }

            // Сохраняем язык в cookie на 30 дней
            Cookie localeCookie = new Cookie(LOCALE_COOKIE, langParam);
            localeCookie.setMaxAge(30 * 24 * 60 * 60);
            localeCookie.setPath("/");
            httpResponse.addCookie(localeCookie);

            logger.info("Язык изменен на: {}", locale.getLanguage());
        }

        // Определяем текущую локаль
        Locale currentLocale = null;

        if (session != null && session.getAttribute(LOCALE_ATTR) != null) {
            currentLocale = (Locale) session.getAttribute(LOCALE_ATTR);
        } else if (httpRequest.getCookies() != null) {
            // Пробуем взять из cookie
            for (Cookie cookie : httpRequest.getCookies()) {
                if (LOCALE_COOKIE.equals(cookie.getName())) {
                    String lang = cookie.getValue();
                    currentLocale = switch (lang) {
                        case "en" -> new Locale("en", "US");
                        case "be" -> new Locale("be", "BY");
                        default -> new Locale("ru", "RU");
                    };
                    break;
                }
            }
        }

        if (currentLocale == null) {
            currentLocale = new Locale("ru", "RU"); // русский по умолчанию
        }

        if (session != null) {
            session.setAttribute(LOCALE_ATTR, currentLocale);
        }

        request.setAttribute("currentLocale", currentLocale);

        chain.doFilter(request, response);
    }

    @Override
    public void destroy() {
        logger.info("LocaleFilter уничтожен");
    }
}