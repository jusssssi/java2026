<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <title>Регистрация</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    <style>
        .register-form {
            max-width: 500px;
            margin: 0 auto;
        }
        .form-row {
            display: flex;
            gap: 1rem;
        }
        .form-row .form-group {
            flex: 1;
        }
        .error-text {
            color: #e74c3c;
            font-size: 0.85rem;
            margin-top: 0.25rem;
        }
    </style>
</head>
<body>
<div class="container">
    <div class="header">
        <h1>📝 Регистрация</h1>
        <div class="nav-menu">
            <a href="${pageContext.request.contextPath}/">🏠 Главная</a>
            <a href="${pageContext.request.contextPath}/auth/showLogin">🔑 Вход</a>
        </div>
    </div>

    <div class="form-container register-form">
        <h2>Создание нового аккаунта</h2>

        <% if (request.getAttribute("error") != null) { %>
        <div class="message error">
            <%= request.getAttribute("error") %>
        </div>
        <% } %>

        <form action="${pageContext.request.contextPath}/auth/register" method="post">
            <div class="form-group">
                <label for="username">Имя пользователя *</label>
                <input type="text" id="username" name="username"
                       value="<%= request.getAttribute("username") != null ? request.getAttribute("username") : "" %>"
                       required placeholder="От 3 символов">
                <% if (request.getAttribute("usernameError") != null) { %>
                <div class="error-text"><%= request.getAttribute("usernameError") %></div>
                <% } %>
            </div>

            <div class="form-group">
                <label for="email">Email *</label>
                <input type="email" id="email" name="email"
                       value="<%= request.getAttribute("email") != null ? request.getAttribute("email") : "" %>"
                       required placeholder="your@email.com">
                <% if (request.getAttribute("emailError") != null) { %>
                <div class="error-text"><%= request.getAttribute("emailError") %></div>
                <% } %>
            </div>

            <div class="form-row">
                <div class="form-group">
                    <label for="firstName">Имя</label>
                    <input type="text" id="firstName" name="firstName"
                           value="<%= request.getAttribute("firstName") != null ? request.getAttribute("firstName") : "" %>"
                           placeholder="Иван">
                </div>

                <div class="form-group">
                    <label for="lastName">Фамилия</label>
                    <input type="text" id="lastName" name="lastName"
                           value="<%= request.getAttribute("lastName") != null ? request.getAttribute("lastName") : "" %>"
                           placeholder="Иванов">
                </div>
            </div>

            <div class="form-group">
                <label for="phone">Телефон</label>
                <input type="text" id="phone" name="phone"
                       value="<%= request.getAttribute("phone") != null ? request.getAttribute("phone") : "" %>"
                       placeholder="+375 XX XXX-XX-XX">
            </div>

            <div class="form-row">
                <div class="form-group">
                    <label for="password">Пароль *</label>
                    <input type="password" id="password" name="password" required placeholder="Минимум 6 символов">
                    <% if (request.getAttribute("passwordError") != null) { %>
                    <div class="error-text"><%= request.getAttribute("passwordError") %></div>
                    <% } %>
                </div>

                <div class="form-group">
                    <label for="confirmPassword">Подтверждение *</label>
                    <input type="password" id="confirmPassword" name="confirmPassword" required>
                    <% if (request.getAttribute("confirmPasswordError") != null) { %>
                    <div class="error-text"><%= request.getAttribute("confirmPasswordError") %></div>
                    <% } %>
                </div>
            </div>

            <div style="text-align: center; margin-top: 2rem;">
                <button type="submit" class="btn btn-success">📝 Зарегистрироваться</button>
                <button type="reset" class="btn">🔄 Очистить</button>
            </div>
        </form>

        <p style="text-align: center; margin-top: 1rem;">
            Уже есть аккаунт? <a href="${pageContext.request.contextPath}/auth/showLogin">Войдите</a>
        </p>
    </div>
</div>

<script src="${pageContext.request.contextPath}/js/script.js"></script>
</body>
</html>