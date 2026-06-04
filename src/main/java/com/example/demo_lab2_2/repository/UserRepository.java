package com.example.demo_lab2_2.repository;

import com.example.demo_lab2_2.model.User;
import com.example.demo_lab2_2.util.ConnectionPool;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UserRepository {
    private static final Logger logger = LogManager.getLogger(UserRepository.class);
    private final ConnectionPool connectionPool;

    // Пагинация
    private static final String FIND_ALL_PAGINATED_SQL =
            "SELECT * FROM users ORDER BY id LIMIT ? OFFSET ?";
    private static final String COUNT_USERS_SQL =
            "SELECT COUNT(*) FROM users";

    public UserRepository() {
        this.connectionPool = ConnectionPool.getInstance();
    }

    public List<User> findAllPaginated(int page, int pageSize) {
        List<User> users = new ArrayList<>();
        int offset = (page - 1) * pageSize;

        try (Connection conn = connectionPool.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(FIND_ALL_PAGINATED_SQL)) {

            pstmt.setInt(1, pageSize);
            pstmt.setInt(2, offset);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    users.add(extractUser(rs));
                }
            }
            logger.info("Загружено {} пользователей (страница {}, размер {})", users.size(), page, pageSize);
        } catch (SQLException e) {
            logger.error("Ошибка при пагинации", e);
        }
        return users;
    }

    public int getTotalUsersCount() {
        try (Connection conn = connectionPool.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(COUNT_USERS_SQL)) {

            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            logger.error("Ошибка подсчета пользователей", e);
        }
        return 0;
    }

    public int getTotalPages(int pageSize) {
        int total = getTotalUsersCount();
        return (int) Math.ceil((double) total / pageSize);
    }

    private User extractUser(ResultSet rs) throws SQLException {
        User user = new User();
        user.setId(rs.getInt("id"));
        user.setUsername(rs.getString("username"));
        user.setEmail(rs.getString("email"));
        user.setPassword(rs.getString("password"));
        user.setFirstName(rs.getString("first_name"));
        user.setLastName(rs.getString("last_name"));
        user.setPhone(rs.getString("phone"));
        user.setRole(rs.getString("role"));
        user.setVerified(rs.getBoolean("verified"));
        user.setAvatar(rs.getString("avatar"));
        return user;
    }
}