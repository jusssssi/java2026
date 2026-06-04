<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <title>Userbook</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<div class="container">
    <div class="header">
        <h1>Userbook</h1>
        <div class="nav-menu">
            <a href="${pageContext.request.contextPath}/">🏠 Главная</a>
            <% if (session.getAttribute("user") != null) { %>
            <span style="color: #27ae60;">👤 ${sessionScope.username}</span>
            <a href="${pageContext.request.contextPath}/auth/showProfile">👤 Профиль</a>
            <%
                Object roleObj = session.getAttribute("userRole");
                String role = roleObj != null ? roleObj.toString() : "";
                if ("ADMIN".equals(role)) {
            %>
            <a href="${pageContext.request.contextPath}/auth/showUsers">👥 Управление пользователями</a>
            <% } %>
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
        <p>Добро пожаловать в систему!</p>
        <% } else { %>
        <div class="message info">
            Для работы с приложением необходимо <a href="${pageContext.request.contextPath}/auth/showRegister">зарегистрироваться</a>
            или <a href="${pageContext.request.contextPath}/auth/showLogin">войти</a>.
        </div>
        <% } %>
    </div>
</div>

<script src="${pageContext.request.contextPath}/js/script.js"></script>
</body>
</html>