package com.example.demo_lab2_2.dao;

import com.example.demo_lab2_2.model.PhoneEntry;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PhoneBookDAO {
    private static final Logger logger = LogManager.getLogger(PhoneBookDAO.class);

    // Параметры подключения к БД
    private static final String URL = "jdbc:mysql://localhost:3306/phonebook_db?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
    private static final String USER = "root";
    private static final String PASSWORD = "cxpvS10_"; // Измените на свой пароль

    // SQL запросы
    private static final String CREATE_TABLE_SQL =
            "CREATE TABLE IF NOT EXISTS phone_entries (" +
                    "id INT AUTO_INCREMENT PRIMARY KEY, " +
                    "last_name VARCHAR(100) NOT NULL, " +
                    "phone_number VARCHAR(20) NOT NULL UNIQUE)";

    private static final String INSERT_SQL =
            "INSERT INTO phone_entries (last_name, phone_number) VALUES (?, ?)";

    private static final String SELECT_ALL_SQL =
            "SELECT * FROM phone_entries ORDER BY last_name";

    private static final String SELECT_BY_ID_SQL =
            "SELECT * FROM phone_entries WHERE id = ?";

    private static final String UPDATE_SQL =
            "UPDATE phone_entries SET last_name = ?, phone_number = ? WHERE id = ?";

    private static final String DELETE_SQL =
            "DELETE FROM phone_entries WHERE id = ?";

    private static final String SEARCH_BY_NAME_SQL =
            "SELECT * FROM phone_entries WHERE last_name LIKE ? ORDER BY last_name";

    // Инициализация - создание таблицы при первом запуске
    static {
        createTableIfNotExists();
    }

    private static void createTableIfNotExists() {
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute(CREATE_TABLE_SQL);
            logger.info("Таблица phone_entries проверена/создана");
        } catch (SQLException e) {
            logger.error("Ошибка при создании таблицы: {}", e.getMessage());
        }
    }

    // Получение соединения с БД
    private static Connection getConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            return DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (ClassNotFoundException e) {
            logger.error("JDBC Driver не найден: {}", e.getMessage());
            throw new SQLException("Driver not found", e);
        }
    }

    // Добавление записи
    public boolean addPhoneEntry(PhoneEntry entry) {
        String methodName = "addPhoneEntry";
        logger.info("{}: Добавление записи: {} {}", methodName,
                entry.getLastName(), entry.getPhoneNumber());

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(INSERT_SQL, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, entry.getLastName());
            pstmt.setString(2, entry.getPhoneNumber());

            int affectedRows = pstmt.executeUpdate();

            if (affectedRows > 0) {
                // Получаем сгенерированный ID
                try (ResultSet rs = pstmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        entry.setId(rs.getInt(1));
                    }
                }
                logger.info("{}: Запись успешно добавлена с ID: {}", methodName, entry.getId());
                return true;
            }
            return false;

        } catch (SQLException e) {
            logger.error("{}: Ошибка при добавлении записи: {}", methodName, e.getMessage());
            return false;
        }
    }

    // Получение всех записей
    public List<PhoneEntry> getAllEntries() {
        List<PhoneEntry> entries = new ArrayList<>();
        String methodName = "getAllEntries";
        logger.debug("{}: Получение всех записей из БД", methodName);

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(SELECT_ALL_SQL)) {

            while (rs.next()) {
                PhoneEntry entry = new PhoneEntry(
                        rs.getInt("id"),
                        rs.getString("last_name"),
                        rs.getString("phone_number")
                );
                entries.add(entry);
            }

            logger.info("{}: Получено {} записей из БД", methodName, entries.size());
            return entries;

        } catch (SQLException e) {
            logger.error("{}: Ошибка при получении записей: {}", methodName, e.getMessage());
            return entries;
        }
    }

    // Поиск по фамилии
    public List<PhoneEntry> searchByLastName(String lastName) {
        List<PhoneEntry> entries = new ArrayList<>();
        String methodName = "searchByLastName";
        logger.info("{}: Поиск по фамилии: {}", methodName, lastName);

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(SEARCH_BY_NAME_SQL)) {

            pstmt.setString(1, "%" + lastName + "%");

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    PhoneEntry entry = new PhoneEntry(
                            rs.getInt("id"),
                            rs.getString("last_name"),
                            rs.getString("phone_number")
                    );
                    entries.add(entry);
                }
            }

            logger.info("{}: Найдено {} записей", methodName, entries.size());
            return entries;

        } catch (SQLException e) {
            logger.error("{}: Ошибка при поиске: {}", methodName, e.getMessage());
            return entries;
        }
    }

    // Получение записи по ID
    public PhoneEntry getEntryById(int id) {
        String methodName = "getEntryById";
        logger.debug("{}: Поиск записи с ID: {}", methodName, id);

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(SELECT_BY_ID_SQL)) {

            pstmt.setInt(1, id);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    PhoneEntry entry = new PhoneEntry(
                            rs.getInt("id"),
                            rs.getString("last_name"),
                            rs.getString("phone_number")
                    );
                    logger.info("{}: Найдена запись: {} {}", methodName,
                            entry.getLastName(), entry.getPhoneNumber());
                    return entry;
                }
            }

            logger.warn("{}: Запись с ID {} не найдена", methodName, id);
            return null;

        } catch (SQLException e) {
            logger.error("{}: Ошибка при поиске по ID: {}", methodName, e.getMessage());
            return null;
        }
    }

    // Обновление записи
    public boolean updateEntry(PhoneEntry entry) {
        String methodName = "updateEntry";
        logger.info("{}: Обновление записи ID {}: {} {}", methodName,
                entry.getId(), entry.getLastName(), entry.getPhoneNumber());

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(UPDATE_SQL)) {

            pstmt.setString(1, entry.getLastName());
            pstmt.setString(2, entry.getPhoneNumber());
            pstmt.setInt(3, entry.getId());

            int affectedRows = pstmt.executeUpdate();
            boolean success = affectedRows > 0;

            if (success) {
                logger.info("{}: Запись успешно обновлена", methodName);
            } else {
                logger.warn("{}: Запись не найдена для обновления", methodName);
            }

            return success;

        } catch (SQLException e) {
            logger.error("{}: Ошибка при обновлении: {}", methodName, e.getMessage());
            return false;
        }
    }

    // Удаление записи
    public boolean deleteEntry(int id) {
        String methodName = "deleteEntry";
        logger.info("{}: Удаление записи с ID: {}", methodName, id);

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(DELETE_SQL)) {

            pstmt.setInt(1, id);

            int affectedRows = pstmt.executeUpdate();
            boolean success = affectedRows > 0;

            if (success) {
                logger.info("{}: Запись успешно удалена", methodName);
            } else {
                logger.warn("{}: Запись с ID {} не найдена", methodName, id);
            }

            return success;

        } catch (SQLException e) {
            logger.error("{}: Ошибка при удалении: {}", methodName, e.getMessage());
            return false;
        }
    }
}