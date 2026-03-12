<%@ page contentType="text/html;charset=UTF-8" language="java" isErrorPage="true" %>
<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <title>Ошибка</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<div class="container">
    <div class="error-container">
        <div class="error-code">⚠️</div>
        <h1>Произошла ошибка</h1>
        <p>${pageContext.exception.message}</p>
        <a href="${pageContext.request.contextPath}/" class="btn">На главную</a>
    </div>
</div>
</body>
</html>