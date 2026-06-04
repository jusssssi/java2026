package com.example.demo_lab2_2.service;

import com.example.demo_lab2_2.dao.UserDAO;
import com.example.demo_lab2_2.model.User;

import java.sql.Timestamp;
import java.util.List;

public class UserService {
    private final UserDAO userDAO;

    public UserService() {
        this.userDAO = new UserDAO();
    }

    public boolean createUser(User user) {
        return userDAO.createUser(user);
    }

    public User findByUsername(String username) {
        return userDAO.findByUsername(username);
    }

    public User findByEmail(String email) {
        return userDAO.findByEmail(email);
    }

    public User findById(int id) {
        return userDAO.findById(id);
    }

    public boolean updateVerificationToken(int userId, String token, Timestamp expiry) {
        return userDAO.updateVerificationToken(userId, token, expiry);
    }

    public User findByVerificationToken(String token) {
        return userDAO.findByVerificationToken(token);
    }

    public boolean verifyUser(int userId) {
        return userDAO.verifyUser(userId);
    }

    public boolean updateUser(User user) {
        return userDAO.updateUser(user);
    }

    public List<User> findAllUsers() {
        return userDAO.findAllUsers();
    }

    public boolean deleteUser(int userId) {
        return userDAO.deleteUser(userId);
    }

    // ← ДОБАВЛЕННЫЙ МЕТОД
    public boolean updateAvatar(int userId, String avatarPath) {
        return userDAO.updateAvatar(userId, avatarPath);
    }
}