<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="com.example.demo_lab2_2.model.PhoneEntry" %>
<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>📞 Телефонная книга</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<div class="container">
    <div class="header">
        <h1>📞 Телефонная книга</h1>
        <div class="nav-menu">
            <a href="${pageContext.request.contextPath}/">🏠 Главная</a>
            <a href="${pageContext.request.contextPath}/phonebook">📋 Все записи</a>
        </div>
    </div>

    <%-- Сообщения об успехе/ошибке --%>
    <% if (session.getAttribute("message") != null) { %>
    <div class="message success">
        <%= session.getAttribute("message") %>
        <% session.removeAttribute("message"); %>
    </div>
    <% } %>

    <% if (session.getAttribute("error") != null) { %>
    <div class="message error">
        <%= session.getAttribute("error") %>
        <% session.removeAttribute("error"); %>
    </div>
    <% } %>

    <%-- Форма добавления новой записи --%>
    <div class="form-container">
        <h2>➕ Добавить новую запись</h2>
        <form action="${pageContext.request.contextPath}/phonebook" method="post" id="addForm">
            <input type="hidden" name="action" value="add">
            <div class="form-group">
                <label for="lastName">Фамилия:</label>
                <input type="text" id="lastName" name="lastName" required placeholder="Введите фамилию">
            </div>
            <div class="form-group">
                <label for="phoneNumber">Телефон:</label>
                <input type="text" id="phoneNumber" name="phoneNumber" required placeholder="+375 XX XXX-XX-XX">
            </div>
            <button type="submit" class="btn btn-success">➕ Добавить</button>
            <button type="button" class="btn" onclick="clearForm()">🔄 Очистить</button>
        </form>
    </div>

    <%-- Форма поиска --%>
    <div class="form-container">
        <h2>🔍 Поиск по фамилии</h2>
        <form action="${pageContext.request.contextPath}/phonebook" method="get">
            <input type="hidden" name="action" value="search">
            <div class="form-group">
                <input type="text" name="lastName" value="${searchTerm}" placeholder="Введите фамилию...">
            </div>
            <button type="submit" class="btn">🔍 Найти</button>
            <a href="${pageContext.request.contextPath}/phonebook">
                <button type="button" class="btn">📋 Все записи</button>
            </a>
        </form>
    </div>

    <%-- Таблица с записями --%>
    <div class="table-container">
        <h2>📋 Записи (всего: ${entryCount})</h2>

        <%
            List<PhoneEntry> entries = (List<PhoneEntry>) request.getAttribute("entries");
            if (entries != null && !entries.isEmpty()) {
        %>
        <table id="phoneTable">
            <thead>
            <tr>
                <th>ID</th>
                <th>Фамилия</th>
                <th>Телефон</th>
                <th>Действия</th>
            </tr>
            </thead>
            <tbody>
            <% for (PhoneEntry entry : entries) { %>
            <tr>
                <td><%= entry.getId() %></td>
                <td><%= entry.getLastName() %></td>
                <td><%= entry.getPhoneNumber() %></td>
                <td class="actions">
                    <a href="${pageContext.request.contextPath}/phonebook?action=edit&id=<%= entry.getId() %>">
                        <button type="button" class="btn">✏️ Редактировать</button>
                    </a>
                    <form action="${pageContext.request.contextPath}/phonebook" method="post" style="display:inline;">
                        <input type="hidden" name="action" value="delete">
                        <input type="hidden" name="id" value="<%= entry.getId() %>">
                        <button type="submit" class="btn btn-danger delete-btn">🗑️ Удалить</button>
                    </form>
                </td>
            </tr>
            <% } %>
            </tbody>
        </table>

        <div style="margin-top: 1rem; display: flex; gap: 1rem;">
            <button onclick="exportToCSV()" class="btn">📥 Экспорт в CSV</button>
            <button onclick="filterTable()" class="btn">🔍 Показать поиск</button>
        </div>

        <% } else { %>
        <p style="text-align: center; padding: 2rem;">Записей не найдено. Добавьте первую запись!</p>
        <% } %>
    </div>
</div>

<script src="${pageContext.request.contextPath}/js/script.js"></script>
</body>
</html>