package com.example.demo_lab2_2.util;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.sql.Connection;

/**
 * Прокси для перехвата вызова close() у соединения.
 * Вместо реального закрытия соединение возвращается в пул.
 */
public class ConnectionProxy implements InvocationHandler {

    private static final Logger logger = LogManager.getLogger(ConnectionProxy.class);

    private final Connection originalConnection;
    private final ConnectionPool pool;

    private ConnectionProxy(Connection originalConnection, ConnectionPool pool) {
        this.originalConnection = originalConnection;
        this.pool = pool;
    }

    /**
     * Создаёт прокси-обёртку для соединения.
     */
    public static Connection wrap(Connection connection, ConnectionPool pool) {
        return (Connection) Proxy.newProxyInstance(
                Connection.class.getClassLoader(),
                new Class<?>[]{Connection.class},
                new ConnectionProxy(connection, pool)
        );
    }

    @Override
    public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
        String methodName = method.getName();

        // Перехватываем вызов close()
        if ("close".equals(methodName)) {
            logger.debug("Перехвачен close(), возвращаем соединение в пул вместо закрытия");
            pool.releaseConnection(originalConnection);
            return null;
        }

        // Для isClosed() возвращаем реальное состояние оригинального соединения
        if ("isClosed".equals(methodName)) {
            return originalConnection.isClosed();
        }

        // Все остальные методы делегируем оригинальному соединению
        return method.invoke(originalConnection, args);
    }
}