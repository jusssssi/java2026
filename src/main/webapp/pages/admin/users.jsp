<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="com.example.demo_lab2_2.model.User" %>
<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <title>Управление пользователями</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    <style>
        .admin-container { max-width: 1200px; margin: 0 auto; }
        .user-table { width: 100%; border-collapse: collapse; margin-top: 20px; }
        .user-table th, .user-table td { padding: 12px; text-align: left; border-bottom: 1px solid #ddd; }
        .user-table th { background-color: #667eea; color: white; }
        .user-table tr:hover { background-color: #f5f5f5; }
        .btn-danger { background-color: #e74c3c; color: white; border: none; padding: 5px 10px; border-radius: 3px; cursor: pointer; }
        .btn-danger:hover { background-color: #c0392b; }
        .btn-warning { background-color: #f39c12; color: white; border: none; padding: 5px 10px; border-radius: 3px; cursor: pointer; }
        .verified-yes { color: #27ae60; font-weight: bold; }
        .verified-no { color: #e74c3c; font-weight: bold; }
        .admin-badge { background-color: #e74c3c; color: white; padding: 2px 6px; border-radius: 3px; font-size: 12px; }
        .user-badge { background-color: #27ae60; color: white; padding: 2px 6px; border-radius: 3px; font-size: 12px; }
    </style>
</head>
<body>
<div class="container">
    <div class="header">
        <h1>👥 Управление пользователями</h1>
        <div class="nav-menu">
            <a href="${pageContext.request.contextPath}/">🏠 Главная</a>
            <a href="${pageContext.request.contextPath}/auth/showProfile">👤 Профиль</a>
            <a href="${pageContext.request.contextPath}/auth/showUsers">👥 Пользователи</a>
            <a href="${pageContext.request.contextPath}/auth/logout">🚪 Выход</a>
        </div>
    </div>

    <div class="admin-container">
        <h2>Список пользователей</h2>

        <% if (request.getAttribute("message") != null) { %>
        <div class="message success">
            <%= request.getAttribute("message") %>
        </div>
        <% } %>

        <% if (request.getAttribute("error") != null) { %>
        <div class="message error">
            <%= request.getAttribute("error") %>
        </div>
        <% } %>

        <%
            List<User> users = (List<User>) request.getAttribute("users");
            User currentUser = (User) session.getAttribute("user");
            if (users != null && !users.isEmpty()) {
        %>

        <table class="user-table">
            <thead>
            <tr>
                <th>ID</th>
                <th>Имя пользователя</th>
                <th>Email</th>
                <th>Имя</th>
                <th>Фамилия</th>
                <th>Телефон</th>
                <th>Роль</th>
                <th>Подтвержден</th>
                <th>Действия</th>
            </tr>
            </thead>
            <tbody>
            <% for (User user : users) { %>
            <tr>
                <td><%= user.getId() %></td>
                <td><%= user.getUsername() %></td>
                <td><%= user.getEmail() %></td>
                <td><%= user.getFirstName() != null ? user.getFirstName() : "-" %></td>
                <td><%= user.getLastName() != null ? user.getLastName() : "-" %></td>
                <td><%= user.getPhone() != null ? user.getPhone() : "-" %></td>
                <td>
                    <% if ("ADMIN".equals(user.getRole())) { %>
                    <span class="admin-badge">ADMIN</span>
                    <% } else { %>
                    <span class="user-badge">USER</span>
                    <% } %>
                </td>
                <td class="<%= user.isVerified() ? "verified-yes" : "verified-no" %>">
                    <%= user.isVerified() ? "✓ Да" : "✗ Нет" %>
                </td>
                <td>
                    <% if (user.getId() != currentUser.getId()) { %>
                    <form action="${pageContext.request.contextPath}/auth/deleteUser" method="post"
                          onsubmit="return confirm('Вы уверены, что хотите удалить пользователя <%= user.getUsername() %>?');">
                        <input type="hidden" name="id" value="<%= user.getId() %>">
                        <button type="submit" class="btn-danger">🗑️ Удалить</button>
                    </form>
                    <% } else { %>
                    <span style="color: #999;">Текущий пользователь</span>
                    <% } %>
                </td>
            </tr>
            <% } %>
            </tbody>
        </table>

        <p style="margin-top: 20px;"><strong>Всего пользователей: <%= users.size() %></strong></p>

        <% } else { %>
        <div class="message info">
            Пользователи не найдены.
        </div>
        <% } %>
    </div>
</div>

<script src="${pageContext.request.contextPath}/js/script.js"></script>
</body>
</html>