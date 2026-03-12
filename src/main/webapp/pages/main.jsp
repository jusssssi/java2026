<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <title>Результат</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<div class="container">
    <div class="header">
        <h1>Результат вычисления</h1>
        <div class="nav-menu">
            <a href="${pageContext.request.contextPath}/">🏠 Главная</a>
            <a href="${pageContext.request.contextPath}/phonebook">📞 Телефонная книга</a>
        </div>
    </div>

    <div class="form-container" style="text-align: center;">
        <h2>Ваше число, умноженное на 2:</h2>
        <div style="font-size: 4rem; color: #667eea; margin: 2rem;">
            <%= request.getAttribute("result") %>
        </div>
        <a href="${pageContext.request.contextPath}/" class="btn">На главную</a>
    </div>
</div>
</body>
</html>