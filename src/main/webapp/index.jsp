<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <title>Лабораторная работа 2.2</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<div class="container">
    <div class="header">
        <h1>Лабораторная работа 2.2</h1>
        <div class="nav-menu">
            <a href="${pageContext.request.contextPath}/">🏠 Главная</a>
            <a href="${pageContext.request.contextPath}/phonebook">📞 Телефонная книга</a>
            <a href="${pageContext.request.contextPath}/hello?num=5">🧮 Умножение</a>
            <% if (session.getAttribute("user") != null) { %>
            <span style="color: #27ae60;">👤 ${sessionScope.username}</span>
            <a href="${pageContext.request.contextPath}/auth/logout">🚪 Выход</a>
            <% } else { %>
            <a href="${pageContext.request.contextPath}/auth/showRegister">📝 Регистрация</a>
            <a href="${pageContext.request.contextPath}/auth/showLogin">🔑 Вход</a>
            <% } %>
        </div>
    </div>

    <div class="form-container">
        <h2>Добро пожаловать!</h2>

        <% if (session.getAttribute("user") != null) { %>
        <div class="message success">
            Вы вошли как <strong>${sessionScope.username}</strong>
        </div>
        <% } %>

        <p>Выберите раздел для работы:</p>
        <ul>
            <li><strong>Телефонная книга</strong> - работа с базой данных</li>
            <li><strong>Умножение на 2</strong> - тестовый сервлет</li>
            <li><strong>Регистрация/Вход</strong> - создание аккаунта</li>
        </ul>

        <h3>Проверка умножения:</h3>
        <form action="${pageContext.request.contextPath}/hello" method="get">
            <div class="form-group">
                <label>Введите число:</label>
                <input type="text" name="num" placeholder="Например: 5" required>
            </div>
            <button type="submit" class="btn">🧮 Умножить на 2</button>
        </form>
    </div>
</div>

<script src="${pageContext.request.contextPath}/js/script.js"></script>
</body>
</html>