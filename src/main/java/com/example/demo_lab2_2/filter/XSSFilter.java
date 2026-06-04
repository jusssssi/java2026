package com.example.demo_lab2_2.filter;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;

@WebFilter("/*")
public class XSSFilter implements Filter {

    private static final Logger logger = LogManager.getLogger(XSSFilter.class);

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        logger.info("XSSFilter инициализирован");
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest httpRequest = (HttpServletRequest) request;

        // Не применяем XSS фильтрацию к запросам downloadAvatar (пути с аватарами)
        String path = httpRequest.getRequestURI();
        if (path != null && path.contains("/downloadAvatar")) {
            chain.doFilter(request, response);
            return;
        }

        chain.doFilter(new XSSRequestWrapper(httpRequest), response);
    }

    private static class XSSRequestWrapper extends HttpServletRequestWrapper {

        public XSSRequestWrapper(HttpServletRequest request) {
            super(request);
        }

        @Override
        public String getParameter(String name) {
            String value = super.getParameter(name);
            return stripXSS(value);
        }

        @Override
        public String[] getParameterValues(String name) {
            String[] values = super.getParameterValues(name);
            if (values == null) return null;

            String[] sanitized = new String[values.length];
            for (int i = 0; i < values.length; i++) {
                sanitized[i] = stripXSS(values[i]);
            }
            return sanitized;
        }

        private String stripXSS(String value) {
            if (value == null) return null;

            // Очистка от XSS
            value = value.replaceAll("(?i)<script.*?>.*?</script.*?>", "");
            value = value.replaceAll("(?i)<.*?javascript:.*?>", "");
            value = value.replaceAll("(?i)<.*?onload=.*?>", "");
            value = value.replaceAll("(?i)<.*?onerror=.*?>", "");
            value = value.replaceAll("(?i)<.*?onclick=.*?>", "");
            value = value.replaceAll("(?i)<.*?onmouseover=.*?>", "");
            value = value.replaceAll("(?i)<.*?onfocus=.*?>", "");
            value = value.replaceAll("(?i)<.*?onblur=.*?>", "");

            // Экранирование HTML спецсимволов (НЕ заменяем слеши!)
            value = value.replace("&", "&amp;")
                    .replace("<", "&lt;")
                    .replace(">", "&gt;")
                    .replace("\"", "&quot;")
                    .replace("'", "&#x27;");

            return value;
        }
    }

    @Override
    public void destroy() {
        logger.info("XSSFilter уничтожен");
    }
}