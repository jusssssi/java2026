package com.example.demo_lab2_2.util;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.ArrayDeque;
import java.util.Queue;
import java.util.concurrent.locks.ReentrantLock;

public class ConnectionPool {
    private static final Logger logger = LogManager.getLogger(ConnectionPool.class);
    private static final String URL = "jdbc:mysql://localhost:3306/userbook_db?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
    private static final String USER = "root";
    private static final String PASSWORD = "cxpvS10_";
    private static final int MAX_POOL_SIZE = 10;
    private static final int INITIAL_POOL_SIZE = 5;

    private static volatile ConnectionPool instance;

    // Используем ArrayDeque вместо LinkedBlockingQueue (требование)
    private final Queue<Connection> connectionPool;
    private final ReentrantLock lock = new ReentrantLock();

    private boolean initialized = false;

    private ConnectionPool() {
        this.connectionPool = new ArrayDeque<>(MAX_POOL_SIZE);
        initializePool();
    }

    public static ConnectionPool getInstance() {
        if (instance == null) {
            synchronized (ConnectionPool.class) {
                if (instance == null) {
                    instance = new ConnectionPool();
                }
            }
        }
        return instance;
    }

    private void initializePool() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            lock.lock();
            try {
                for (int i = 0; i < INITIAL_POOL_SIZE; i++) {
                    connectionPool.offer(createConnection());
                }
                initialized = true;
                logger.info("Пул соединений инициализирован с {} соединениями (ArrayDeque)", INITIAL_POOL_SIZE);
            } finally {
                lock.unlock();
            }
        } catch (ClassNotFoundException e) {
            logger.error("JDBC Driver не найден", e);
            throw new RuntimeException("Failed to initialize connection pool", e);
        }
    }

    private Connection createConnection() {
        try {
            Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
            // Оборачиваем в прокси
            return ConnectionProxy.wrap(conn, this);
        } catch (SQLException e) {
            logger.error("Ошибка при создании соединения", e);
            throw new RuntimeException("Failed to create database connection", e);
        }
    }

    /**
     * Получить соединение из пула.
     * Если пул пуст и не достигнут максимум - создаёт новое.
     */
    public Connection getConnection() {
        lock.lock();
        try {
            Connection connection = connectionPool.poll();

            if (connection == null) {
                if (connectionPool.size() < MAX_POOL_SIZE) {
                    logger.debug("Пул пуст, создаём новое соединение");
                    connection = createConnection();
                } else {
                    logger.warn("Пул достиг максимума, ожидаем освобождения...");
                    // Ожидаем до 5 секунд
                    long startTime = System.currentTimeMillis();
                    while (connection == null && (System.currentTimeMillis() - startTime) < 5000) {
                        try {
                            Thread.sleep(100);
                            connection = connectionPool.poll();
                        } catch (InterruptedException e) {
                            Thread.currentThread().interrupt();
                            throw new RuntimeException("Interrupted while waiting for connection", e);
                        }
                    }
                    if (connection == null) {
                        throw new RuntimeException("Connection pool timeout - no available connections");
                    }
                }
            }

            logger.debug("Выдано соединение, в пуле осталось: {}", connectionPool.size());
            return connection;

        } finally {
            lock.unlock();
        }
    }

    /**
     * Вернуть соединение в пул.
     * Этот метод вызывается из ConnectionProxy при вызове close().
     */
    public void releaseConnection(Connection connection) {
        if (connection == null || !initialized) {
            return;
        }

        lock.lock();
        try {
            if (!connection.isClosed()) {
                connectionPool.offer(connection);
                logger.debug("Соединение возвращено в пул, в пуле: {}", connectionPool.size());
            } else {
                logger.debug("Соединение закрыто, создаём новое вместо него");
                connectionPool.offer(createConnection());
            }
        } catch (SQLException e) {
            logger.error("Ошибка при возврате соединения", e);
            // В случае ошибки всё равно добавляем новое соединение
            connectionPool.offer(createConnection());
        } finally {
            lock.unlock();
        }
    }

    /**
     * Закрыть все соединения в пуле (при завершении приложения).
     */
    public void closeAllConnections() {
        lock.lock();
        try {
            initialized = false;
            Connection connection;
            while ((connection = connectionPool.poll()) != null) {
                try {
                    if (!connection.isClosed()) {
                        connection.close();
                    }
                } catch (SQLException e) {
                    logger.error("Ошибка при закрытии соединения", e);
                }
            }
            logger.info("Все соединения закрыты");
        } finally {
            lock.unlock();
        }
    }

    /**
     * Получить текущий размер пула (для мониторинга).
     */
    public int getPoolSize() {
        lock.lock();
        try {
            return connectionPool.size();
        } finally {
            lock.unlock();
        }
    }
}