package com.example.demo_lab2_2.model;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UserDAO {
    private static final Logger logger = LogManager.getLogger(UserDAO.class);

    private static final String URL = "jdbc:mysql://localhost:3306/phonebook_db?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
    private static final String USER = "root";
    private static final String PASSWORD = "cxpvS10_";

    // SQL запросы
    private static final String CREATE_TABLE_SQL =
            "CREATE TABLE IF NOT EXISTS users (" +
                    "id INT AUTO_INCREMENT PRIMARY KEY, " +
                    "username VARCHAR(50) UNIQUE NOT NULL, " +
                    "email VARCHAR(100) UNIQUE NOT NULL, " +
                    "password VARCHAR(255) NOT NULL, " +
                    "first_name VARCHAR(50), " +
                    "last_name VARCHAR(50), " +
                    "phone VARCHAR(20), " +
                    "role VARCHAR(20) DEFAULT 'USER', " +
                    "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)";

    private static final String INSERT_USER_SQL =
            "INSERT INTO users (username, email, password, first_name, last_name, phone, role) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?)";

    private static final String FIND_BY_USERNAME_SQL =
            "SELECT * FROM users WHERE username = ?";

    private static final String FIND_BY_EMAIL_SQL =
            "SELECT * FROM users WHERE email = ?";

    private static final String FIND_BY_ID_SQL =
            "SELECT * FROM users WHERE id = ?";

    static {
        createTableIfNotExists();
    }

    private static void createTableIfNotExists() {
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute(CREATE_TABLE_SQL);
            logger.info("Таблица users проверена/создана");
        } catch (SQLException e) {
            logger.error("Ошибка при создании таблицы users: {}", e.getMessage());
        }
    }

    private static Connection getConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            return DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (ClassNotFoundException e) {
            logger.error("JDBC Driver не найден: {}", e.getMessage());
            throw new SQLException("Driver not found", e);
        }
    }

    // Создание нового пользователя
    public boolean createUser(User user) {
        String methodName = "createUser";
        logger.info("{}: Создание пользователя: {}", methodName, user.getUsername());

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(INSERT_USER_SQL, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, user.getUsername());
            pstmt.setString(2, user.getEmail());
            pstmt.setString(3, user.getPassword());
            pstmt.setString(4, user.getFirstName());
            pstmt.setString(5, user.getLastName());
            pstmt.setString(6, user.getPhone());
            pstmt.setString(7, user.getRole());

            int affectedRows = pstmt.executeUpdate();

            if (affectedRows > 0) {
                try (ResultSet rs = pstmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        user.setId(rs.getInt(1));
                    }
                }
                logger.info("{}: Пользователь создан с ID: {}", methodName, user.getId());
                return true;
            }
            return false;

        } catch (SQLException e) {
            logger.error("{}: Ошибка при создании пользователя: {}", methodName, e.getMessage());
            return false;
        }
    }

    // Поиск пользователя по имени
    public User findByUsername(String username) {
        String methodName = "findByUsername";
        logger.debug("{}: Поиск пользователя: {}", methodName, username);

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(FIND_BY_USERNAME_SQL)) {

            pstmt.setString(1, username);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return extractUserFromResultSet(rs);
                }
            }

            return null;

        } catch (SQLException e) {
            logger.error("{}: Ошибка при поиске пользователя: {}", methodName, e.getMessage());
            return null;
        }
    }

    // Поиск пользователя по email
    public User findByEmail(String email) {
        String methodName = "findByEmail";
        logger.debug("{}: Поиск по email: {}", methodName, email);

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(FIND_BY_EMAIL_SQL)) {

            pstmt.setString(1, email);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return extractUserFromResultSet(rs);
                }
            }

            return null;

        } catch (SQLException e) {
            logger.error("{}: Ошибка при поиске по email: {}", methodName, e.getMessage());
            return null;
        }
    }

    // Поиск пользователя по ID
    public User findById(int id) {
        String methodName = "findById";
        logger.debug("{}: Поиск по ID: {}", methodName, id);

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(FIND_BY_ID_SQL)) {

            pstmt.setInt(1, id);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return extractUserFromResultSet(rs);
                }
            }

            return null;

        } catch (SQLException e) {
            logger.error("{}: Ошибка при поиске по ID: {}", methodName, e.getMessage());
            return null;
        }
    }

    private User extractUserFromResultSet(ResultSet rs) throws SQLException {
        User user = new User();
        user.setId(rs.getInt("id"));
        user.setUsername(rs.getString("username"));
        user.setEmail(rs.getString("email"));
        user.setPassword(rs.getString("password"));
        user.setFirstName(rs.getString("first_name"));
        user.setLastName(rs.getString("last_name"));
        user.setPhone(rs.getString("phone"));
        user.setRole(rs.getString("role"));
        return user;
    }
}