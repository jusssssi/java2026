<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <title>Вход в систему</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<div class="container">
    <div class="header">
        <h1>🔑 Вход в систему</h1>
        <div class="nav-menu">
            <a href="${pageContext.request.contextPath}/">🏠 Главная</a>
            <a href="${pageContext.request.contextPath}/auth/showRegister">📝 Регистрация</a>
        </div>
    </div>

    <div class="form-container" style="max-width: 400px; margin: 0 auto;">
        <h2>Вход</h2>

        <!-- БЛОК ДЛЯ СООБЩЕНИЙ (ДОБАВИТЬ ЭТОТ КОД) -->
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
        <% if (request.getAttribute("verificationRequired") != null && (Boolean)request.getAttribute("verificationRequired")) { %>
        <div class="message info" style="background: #fff3cd; border-color: #ffc107;">
            <p><strong>📧 Email не подтвержден!</strong></p>
            <p>Нажмите кнопку ниже, чтобы получить новое письмо с подтверждением.</p>
            <form action="${pageContext.request.contextPath}/auth/resendVerification" method="post" style="margin-top: 10px;">
                <input type="hidden" name="email" value="<%= request.getAttribute("userEmail") %>">
                <input type="hidden" name="username" value="<%= request.getAttribute("userUsername") %>">
                <button type="submit" class="btn btn-warning" style="background: #ffc107; color: #333;">
                    📧 Отправить письмо повторно
                </button>
            </form>
        </div>
        <% } %>

        <form action="${pageContext.request.contextPath}/auth/login" method="post">
            <div class="form-group">
                <label for="username">Имя пользователя</label>
                <input type="text" id="username" name="username"
                       value="<%= request.getAttribute("username") != null ? request.getAttribute("username") : "" %>"
                       required>
            </div>

            <div class="form-group">
                <label for="password">Пароль</label>
                <input type="password" id="password" name="password" required>
            </div>

            <div style="text-align: center; margin-top: 2rem;">
                <button type="submit" class="btn btn-success">🔑 Войти</button>
            </div>
        </form>

        <p style="text-align: center; margin-top: 1rem;">
            Нет аккаунта? <a href="${pageContext.request.contextPath}/auth/showRegister">Зарегистрируйтесь</a>
        </p>
    </div>
</div>

<script src="${pageContext.request.contextPath}/js/script.js"></script>
<style>
    .btn-warning {
        background: #ffc107;
        color: #333;
        border: none;
        padding: 8px 16px;
        border-radius: 5px;
        cursor: pointer;
    }
    .btn-warning:hover {
        background: #e0a800;
    }
</style>
</body>
</html>