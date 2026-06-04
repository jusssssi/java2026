<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <title>Регистрация</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    <style>
        .register-form { max-width: 500px; margin: 0 auto; }
        .form-row { display: flex; gap: 1rem; }
        .form-row .form-group { flex: 1; }
        .error-text { color: #e74c3c; font-size: 0.85rem; margin-top: 0.25rem; }
        .input-error { border-color: #e74c3c !important; }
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

        <form action="${pageContext.request.contextPath}/auth/register" method="post" id="registerForm" novalidate>
            <div class="form-group">
                <label for="username">Имя пользователя *</label>
                <input type="text" id="username" name="username"
                       value="<%= request.getAttribute("username") != null ? request.getAttribute("username") : "" %>"
                       class="<%= request.getAttribute("usernameError") != null ? "input-error" : "" %>">
                <% if (request.getAttribute("usernameError") != null) { %>
                <div class="error-text"><%= request.getAttribute("usernameError") %></div>
                <% } %>
                <small>Только буквы (русские/английские), цифры и подчеркивание. От 3 до 50 символов.</small>
            </div>

            <div class="form-group">
                <label for="email">Email *</label>
                <input type="email" id="email" name="email"
                       value="<%= request.getAttribute("email") != null ? request.getAttribute("email") : "" %>"
                       class="<%= request.getAttribute("emailError") != null ? "input-error" : "" %>">
                <% if (request.getAttribute("emailError") != null) { %>
                <div class="error-text"><%= request.getAttribute("emailError") %></div>
                <% } %>
            </div>

            <div class="form-row">
                <div class="form-group">
                    <label for="firstName">Имя</label>
                    <input type="text" id="firstName" name="firstName"
                           value="<%= request.getAttribute("firstName") != null ? request.getAttribute("firstName") : "" %>"
                           class="<%= request.getAttribute("firstNameError") != null ? "input-error" : "" %>">
                    <% if (request.getAttribute("firstNameError") != null) { %>
                    <div class="error-text"><%= request.getAttribute("firstNameError") %></div>
                    <% } %>
                </div>

                <div class="form-group">
                    <label for="lastName">Фамилия</label>
                    <input type="text" id="lastName" name="lastName"
                           value="<%= request.getAttribute("lastName") != null ? request.getAttribute("lastName") : "" %>"
                           class="<%= request.getAttribute("lastNameError") != null ? "input-error" : "" %>">
                    <% if (request.getAttribute("lastNameError") != null) { %>
                    <div class="error-text"><%= request.getAttribute("lastNameError") %></div>
                    <% } %>
                </div>
            </div>

            <div class="form-group">
                <label for="phone">Телефон</label>
                <input type="text" id="phone" name="phone"
                       value="<%= request.getAttribute("phone") != null ? request.getAttribute("phone") : "" %>"
                       placeholder="+375 XX XXX-XX-XX"
                       class="<%= request.getAttribute("phoneError") != null ? "input-error" : "" %>">
                <% if (request.getAttribute("phoneError") != null) { %>
                <div class="error-text"><%= request.getAttribute("phoneError") %></div>
                <% } %>
                <small>Необязательно. Формат: +375 XX XXX-XX-XX</small>
            </div>

            <div class="form-row">
                <div class="form-group">
                    <label for="password">Пароль *</label>
                    <input type="password" id="password" name="password"
                           class="<%= request.getAttribute("passwordError") != null ? "input-error" : "" %>">
                    <% if (request.getAttribute("passwordError") != null) { %>
                    <div class="error-text"><%= request.getAttribute("passwordError") %></div>
                    <% } %>
                    <small>Минимум 6 символов</small>
                </div>

                <div class="form-group">
                    <label for="confirmPassword">Подтверждение *</label>
                    <input type="password" id="confirmPassword" name="confirmPassword"
                           class="<%= request.getAttribute("confirmPasswordError") != null ? "input-error" : "" %>">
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

<script>
    document.getElementById('registerForm').addEventListener('submit', function(e) {
        let isValid = true;
        const errors = {};

        const username = document.getElementById('username').value;
        if (!username || username.trim().length < 3) {
            errors.usernameError = 'Имя пользователя должно содержать минимум 3 символа';
            isValid = false;
        } else if (!/^[a-zA-Zа-яА-Я0-9_]+$/.test(username)) {
            errors.usernameError = 'Имя пользователя может содержать только буквы (русские/английские), цифры и подчеркивание';
            isValid = false;
        }

        const email = document.getElementById('email').value;
        const emailRegex = /^[A-Za-z0-9+_.-]+@(.+)$/;
        if (!email || !emailRegex.test(email)) {
            errors.emailError = 'Введите корректный email';
            isValid = false;
        }

        const password = document.getElementById('password').value;
        if (!password || password.length < 6) {
            errors.passwordError = 'Пароль должен содержать минимум 6 символов';
            isValid = false;
        }

        const confirmPassword = document.getElementById('confirmPassword').value;
        if (password !== confirmPassword) {
            errors.confirmPasswordError = 'Пароли не совпадают';
            isValid = false;
        }

        const phone = document.getElementById('phone').value;
        if (phone && !/^\+?[0-9\s\-()]{7,20}$/.test(phone)) {
            errors.phoneError = 'Некорректный формат телефона';
            isValid = false;
        }

        if (!isValid) {
            e.preventDefault();
            showErrors(errors);
        }
    });

    function showErrors(errors) {
        document.querySelectorAll('.error-text').forEach(el => el.remove());
        document.querySelectorAll('.input-error').forEach(el => el.classList.remove('input-error'));

        for (const [field, message] of Object.entries(errors)) {
            const inputId = field.replace('Error', '');
            const input = document.getElementById(inputId);
            if (input) {
                input.classList.add('input-error');
                const errorDiv = document.createElement('div');
                errorDiv.className = 'error-text';
                errorDiv.textContent = message;
                input.parentNode.appendChild(errorDiv);
            }
        }
    }
</script>

<script src="${pageContext.request.contextPath}/js/script.js"></script>
</body>
</html>