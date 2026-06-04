<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.example.demo_lab2_2.model.User" %>
<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <title>Мой профиль</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    <style>
        .profile-container { max-width: 600px; margin: 0 auto; }
        .info-block { background: #f5f5f5; padding: 15px; border-radius: 10px; margin-bottom: 20px; }
        .info-block p { margin: 5px 0; }
        .info-block strong { color: #667eea; }
        .error-text { color: #e74c3c; font-size: 0.85rem; margin-top: 0.25rem; }
        .avatar-container {
            text-align: center;
            margin-bottom: 20px;
        }
        .avatar {
            width: 150px;
            height: 150px;
            border-radius: 50%;
            object-fit: cover;
            border: 3px solid #667eea;
        }
        .avatar-placeholder {
            width: 150px;
            height: 150px;
            border-radius: 50%;
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            display: flex;
            align-items: center;
            justify-content: center;
            margin: 0 auto;
            color: white;
            font-size: 48px;
        }
        .debug-info {
            background: #f0f0f0;
            padding: 10px;
            margin-bottom: 10px;
            font-size: 12px;
            text-align: left;
            border-radius: 5px;
        }
    </style>
</head>
<body>
<div class="container">
    <div class="header">
        <h1>👤 Мой профиль</h1>
        <div class="nav-menu">
            <a href="${pageContext.request.contextPath}/">🏠 Главная</a>
            <a href="${pageContext.request.contextPath}/auth/showProfile">👤 Профиль</a>
            <a href="${pageContext.request.contextPath}/auth/logout">🚪 Выход</a>
        </div>
    </div>

    <div class="form-container profile-container">
        <h2>Редактирование профиля</h2>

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
            User user = (User) request.getAttribute("user");
            if (user == null && session.getAttribute("user") != null) {
                user = (User) session.getAttribute("user");
            }
            if (user != null) {
        %>

        <!-- Avatar -->
        <div class="avatar-container">
            <!-- Кнопки смены языка -->
            <div style="text-align: right; margin-bottom: 15px;">
                <a href="?lang=ru">🇷🇺 Русский</a> |
                <a href="?lang=en">🇬🇧 English</a> |
                <a href="?lang=be">🇧🇾 Беларуская</a>
            </div>

            <% if (user.getAvatar() != null && !user.getAvatar().isEmpty()) { %>
            <img src="${pageContext.request.contextPath}/auth/downloadAvatar?path=<%= user.getAvatar() %>"
                 class="avatar" alt="Avatar"
                 onerror="console.log('Ошибка загрузки аватара'); this.alt='Ошибка'">
            <% } else { %>
            <div class="avatar-placeholder">
                <%= user.getUsername().charAt(0) %>
            </div>
            <% } %>
        </div>

        <!-- Форма загрузки аватара -->
        <form action="${pageContext.request.contextPath}/auth/uploadAvatar" method="post" enctype="multipart/form-data" style="margin-bottom: 20px;">
            <div class="form-group">
                <label for="avatar">Загрузить аватар</label>
                <input type="file" id="avatar" name="avatar" accept="image/*">
                <small>Максимум 5MB. Поддерживаются: JPG, PNG, GIF</small>
            </div>
            <button type="submit" class="btn">📤 Загрузить</button>
        </form>

        <hr>

        <div class="info-block">
            <p><strong>Имя пользователя:</strong> <%= user.getUsername() %></p>
            <p><strong>Email:</strong> <%= user.getEmail() %></p>
            <p><strong>Роль:</strong> <%= user.getRole() %></p>
            <p><strong>Подтвержден:</strong> <%= user.isVerified() ? "Да" : "Нет" %></p>
        </div>

        <form action="${pageContext.request.contextPath}/auth/updateProfile" method="post">
            <div class="form-group">
                <label for="firstName">Имя</label>
                <input type="text" id="firstName" name="firstName"
                       value="<%= request.getAttribute("firstName") != null ? request.getAttribute("firstName") : (user.getFirstName() != null ? user.getFirstName() : "") %>">
                <% if (request.getAttribute("firstNameError") != null) { %>
                <div class="error-text"><%= request.getAttribute("firstNameError") %></div>
                <% } %>
            </div>

            <div class="form-group">
                <label for="lastName">Фамилия</label>
                <input type="text" id="lastName" name="lastName"
                       value="<%= request.getAttribute("lastName") != null ? request.getAttribute("lastName") : (user.getLastName() != null ? user.getLastName() : "") %>">
                <% if (request.getAttribute("lastNameError") != null) { %>
                <div class="error-text"><%= request.getAttribute("lastNameError") %></div>
                <% } %>
            </div>

            <div class="form-group">
                <label for="phone">Телефон</label>
                <input type="text" id="phone" name="phone"
                       value="<%= request.getAttribute("phone") != null ? request.getAttribute("phone") : (user.getPhone() != null ? user.getPhone() : "") %>"
                       placeholder="+375 XX XXX-XX-XX">
                <% if (request.getAttribute("phoneError") != null) { %>
                <div class="error-text"><%= request.getAttribute("phoneError") %></div>
                <% } %>
                <small>Формат: +375 XX XXX-XX-XX</small>
            </div>

            <div style="text-align: center; margin-top: 2rem;">
                <button type="submit" class="btn btn-success">💾 Сохранить изменения</button>
                <a href="${pageContext.request.contextPath}/">
                    <button type="button" class="btn">🏠 На главную</button>
                </a>
            </div>
        </form>

        <% } else { %>
        <div class="message error">
            Пользователь не найден. <a href="${pageContext.request.contextPath}/auth/showLogin">Войдите</a>
        </div>
        <% } %>
    </div>
</div>

<script src="${pageContext.request.contextPath}/js/script.js"></script>
</body>
</html>