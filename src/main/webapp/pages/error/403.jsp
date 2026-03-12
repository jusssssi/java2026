<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <title>403 - Доступ запрещён</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<div class="container">
    <div class="error-container">
        <div class="error-code">403</div>
        <h1>Доступ запрещён</h1>
        <p>У вас нет прав для просмотра этой страницы.</p>
        <a href="${pageContext.request.contextPath}/" class="btn">На главную</a>
    </div>
</div>
</body>
</html>