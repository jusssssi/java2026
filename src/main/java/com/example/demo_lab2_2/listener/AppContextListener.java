package com.example.demo_lab2_2.listener;

import com.example.demo_lab2_2.util.ConnectionPool;
import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@WebListener
public class AppContextListener implements ServletContextListener {

    private static final Logger logger = LogManager.getLogger(AppContextListener.class);
    private ConnectionPool connectionPool;

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        ServletContext context = sce.getServletContext();

        logger.info("========================================");
        logger.info("🚀 ПРИЛОЖЕНИЕ ЗАПУСКАЕТСЯ");
        logger.info("Время запуска: {}", LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        logger.info("========================================");

        // Читаем параметры из web.xml
        String dbUrl = context.getInitParameter("db.url");
        String dbUser = context.getInitParameter("db.user");
        String dbPassword = context.getInitParameter("db.password");
        String maxPoolSize = context.getInitParameter("db.maxPoolSize");
        String initialPoolSize = context.getInitParameter("db.initialPoolSize");

        logger.info("📊 Параметры подключения к БД:");
        logger.info("   URL: {}", dbUrl);
        logger.info("   User: {}", dbUser);
        logger.info("   Max Pool Size: {}", maxPoolSize);
        logger.info("   Initial Pool Size: {}", initialPoolSize);

        // Сохраняем параметры в атрибуты контекста для доступа из других частей приложения
        context.setAttribute("appName", "Userbook");
        context.setAttribute("appVersion", "1.0.0");
        context.setAttribute("startupTime", LocalDateTime.now());

        // Инициализируем пул соединений (через Singleton он уже создастся при первом вызове)
        connectionPool = ConnectionPool.getInstance();

        logger.info("✅ Пул соединений инициализирован");
        logger.info("========================================");
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        logger.info("========================================");
        logger.info("🛑 ПРИЛОЖЕНИЕ ОСТАНАВЛИВАЕТСЯ");
        logger.info("Время остановки: {}", LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        logger.info("========================================");

        // Закрываем все соединения в пуле
        if (connectionPool != null) {
            connectionPool.closeAllConnections();
            logger.info("Пул соединений закрыт");
        }

        logger.info("Приложение остановлено");
    }
}