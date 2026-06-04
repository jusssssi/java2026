package com.example.demo_lab2_2.dao;

import com.example.demo_lab2_2.model.User;
import com.example.demo_lab2_2.util.ConnectionPool;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UserDAO {
    private static final Logger logger = LogManager.getLogger(UserDAO.class);
    private final ConnectionPool connectionPool;

    private static final String CREATE_TABLE_SQL = """
            CREATE TABLE IF NOT EXISTS users (
                id INT AUTO_INCREMENT PRIMARY KEY,
                username VARCHAR(50) UNIQUE NOT NULL,
                email VARCHAR(100) UNIQUE NOT NULL,
                password VARCHAR(255) NOT NULL,
                first_name VARCHAR(50),
                last_name VARCHAR(50),
                phone VARCHAR(20),
                role VARCHAR(20) DEFAULT 'USER',
                created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                verification_token VARCHAR(255),
                verified BOOLEAN DEFAULT FALSE,
                token_expiry TIMESTAMP,
                avatar VARCHAR(255)
            )
            """;

    private static final String INSERT_USER_SQL = """
            INSERT INTO users (username, email, password, first_name, last_name, phone, role, verified)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?)
            """;

    private static final String FIND_BY_USERNAME_SQL = "SELECT * FROM users WHERE username = ?";
    private static final String FIND_BY_EMAIL_SQL = "SELECT * FROM users WHERE email = ?";
    private static final String FIND_BY_ID_SQL = "SELECT * FROM users WHERE id = ?";
    private static final String FIND_BY_TOKEN_SQL = "SELECT * FROM users WHERE verification_token = ?";
    private static final String UPDATE_VERIFICATION_TOKEN_SQL = "UPDATE users SET verification_token = ?, token_expiry = ? WHERE id = ?";
    private static final String VERIFY_USER_SQL = "UPDATE users SET verified = TRUE, verification_token = NULL WHERE id = ?";
    private static final String UPDATE_USER_SQL = "UPDATE users SET first_name = ?, last_name = ?, phone = ? WHERE id = ?";
    private static final String DELETE_USER_SQL = "DELETE FROM users WHERE id = ?";
    private static final String FIND_ALL_USERS_SQL = "SELECT * FROM users ORDER BY id";
    private static final String UPDATE_AVATAR_SQL = "UPDATE users SET avatar = ? WHERE id = ?";  // ← ДОБАВЛЕНО

    public UserDAO() {
        this.connectionPool = ConnectionPool.getInstance();
        createTableIfNotExists();
    }

    private void createTableIfNotExists() {
        try (Connection conn = connectionPool.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute(CREATE_TABLE_SQL);
            logger.info("Таблица users проверена/создана");
        } catch (SQLException e) {
            logger.error("Ошибка при создании таблицы users: {}", e.getMessage());
        }
    }

    public boolean createUser(User user) {
        logger.info("Создание пользователя: {}", user.getUsername());

        try (Connection conn = connectionPool.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(INSERT_USER_SQL, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, user.getUsername());
            pstmt.setString(2, user.getEmail());
            pstmt.setString(3, user.getPassword());
            pstmt.setString(4, user.getFirstName());
            pstmt.setString(5, user.getLastName());
            pstmt.setString(6, user.getPhone());
            pstmt.setString(7, user.getRole());
            pstmt.setBoolean(8, user.isVerified());

            int affectedRows = pstmt.executeUpdate();

            if (affectedRows > 0) {
                try (ResultSet rs = pstmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        user.setId(rs.getInt(1));
                    }
                }
                logger.info("Пользователь создан с ID: {}", user.getId());
                return true;
            }
            return false;

        } catch (SQLException e) {
            logger.error("Ошибка при создании пользователя: {}", e.getMessage());
            return false;
        }
    }

    public User findByUsername(String username) {
        try (Connection conn = connectionPool.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(FIND_BY_USERNAME_SQL)) {
            pstmt.setString(1, username);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return extractUserFromResultSet(rs);
                }
            }
            return null;
        } catch (SQLException e) {
            logger.error("Ошибка при поиске пользователя: {}", e.getMessage());
            return null;
        }
    }

    public User findByEmail(String email) {
        try (Connection conn = connectionPool.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(FIND_BY_EMAIL_SQL)) {
            pstmt.setString(1, email);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return extractUserFromResultSet(rs);
                }
            }
            return null;
        } catch (SQLException e) {
            logger.error("Ошибка при поиске по email: {}", e.getMessage());
            return null;
        }
    }

    public User findById(int id) {
        try (Connection conn = connectionPool.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(FIND_BY_ID_SQL)) {
            pstmt.setInt(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return extractUserFromResultSet(rs);
                }
            }
            return null;
        } catch (SQLException e) {
            logger.error("Ошибка при поиске по ID: {}", e.getMessage());
            return null;
        }
    }

    public boolean updateVerificationToken(int userId, String token, Timestamp expiry) {
        try (Connection conn = connectionPool.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(UPDATE_VERIFICATION_TOKEN_SQL)) {
            pstmt.setString(1, token);
            pstmt.setTimestamp(2, expiry);
            pstmt.setInt(3, userId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("Ошибка при обновлении токена: {}", e.getMessage());
            return false;
        }
    }

    public User findByVerificationToken(String token) {
        try (Connection conn = connectionPool.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(FIND_BY_TOKEN_SQL)) {
            pstmt.setString(1, token);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return extractUserFromResultSet(rs);
                }
            }
            return null;
        } catch (SQLException e) {
            logger.error("Ошибка при поиске по токену: {}", e.getMessage());
            return null;
        }
    }

    public boolean verifyUser(int userId) {
        try (Connection conn = connectionPool.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(VERIFY_USER_SQL)) {
            pstmt.setInt(1, userId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("Ошибка при подтверждении пользователя: {}", e.getMessage());
            return false;
        }
    }

    public List<User> findAllUsers() {
        List<User> users = new ArrayList<>();
        try (Connection conn = connectionPool.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(FIND_ALL_USERS_SQL)) {
            while (rs.next()) {
                users.add(extractUserFromResultSet(rs));
            }
            logger.info("Найдено {} пользователей", users.size());
        } catch (SQLException e) {
            logger.error("Ошибка при получении пользователей: {}", e.getMessage());
        }
        return users;
    }

    public boolean deleteUser(int userId) {
        logger.info("Удаление пользователя с ID: {}", userId);
        try (Connection conn = connectionPool.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(DELETE_USER_SQL)) {
            pstmt.setInt(1, userId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("Ошибка при удалении пользователя: {}", e.getMessage());
            return false;
        }
    }

    public boolean updateUser(User user) {
        logger.info("Обновление пользователя ID: {}", user.getId());
        try (Connection conn = connectionPool.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(UPDATE_USER_SQL)) {
            pstmt.setString(1, user.getFirstName());
            pstmt.setString(2, user.getLastName());
            pstmt.setString(3, user.getPhone());
            pstmt.setInt(4, user.getId());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("Ошибка при обновлении пользователя: {}", e.getMessage());
            return false;
        }
    }

    // ← ДОБАВЛЕННЫЙ МЕТОД
    public boolean updateAvatar(int userId, String avatarPath) {
        logger.info("Обновление аватара для пользователя ID: {}, путь: {}", userId, avatarPath);
        try (Connection conn = connectionPool.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(UPDATE_AVATAR_SQL)) {
            pstmt.setString(1, avatarPath);
            pstmt.setInt(2, userId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("Ошибка при обновлении аватара: {}", e.getMessage());
            return false;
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
        user.setVerificationToken(rs.getString("verification_token"));
        user.setVerified(rs.getBoolean("verified"));
        user.setTokenExpiry(rs.getTimestamp("token_expiry"));
        user.setAvatar(rs.getString("avatar"));  // ← ДОБАВЛЕНО
        return user;
    }
}