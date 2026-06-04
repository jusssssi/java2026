<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="com.example.demo_lab2_2.model.User" %>
<%@ page import="com.example.demo_lab2_2.util.PaginationHelper" %>
<!DOCTYPE html>
<html lang="ru">
<head>
  <meta charset="UTF-8">
  <title>Управление пользователями</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
  <style>
    .pagination { display: flex; justify-content: center; gap: 5px; margin-top: 20px; flex-wrap: wrap; }
    .pagination a, .pagination span { padding: 8px 12px; border: 1px solid #ddd; border-radius: 5px; text-decoration: none; color: #667eea; }
    .pagination .active { background: #667eea; color: white; border-color: #667eea; }
    .pagination a:hover { background: #764ba2; color: white; }
    .page-size-selector { text-align: right; margin-bottom: 15px; }
    .user-table { width: 100%; border-collapse: collapse; }
    .user-table th, .user-table td { padding: 10px; text-align: left; border-bottom: 1px solid #ddd; }
    .user-table th { background: #667eea; color: white; }
    .btn-danger { background: #e74c3c; color: white; border: none; padding: 5px 10px; border-radius: 3px; cursor: pointer; }
  </style>
</head>
<body>
<div class="container">
  <div class="header">
    <h1>👥 Управление пользователями</h1>
    <div class="nav-menu">
      <a href="${pageContext.request.contextPath}/">🏠 Главная</a>
      <a href="${pageContext.request.contextPath}/auth/showProfile">👤 Профиль</a>
      <a href="${pageContext.request.contextPath}/auth/showUsersPaginated">👥 Пользователи</a>
      <a href="${pageContext.request.contextPath}/auth/logout">🚪 Выход</a>
    </div>
  </div>

  <div class="admin-container">
    <h2>Список пользователей</h2>

    <div class="page-size-selector">
      Показывать:
      <a href="?page=1&size=5">5</a> |
      <a href="?page=1&size=10">10</a> |
      <a href="?page=1&size=20">20</a> |
      <a href="?page=1&size=50">50</a>
    </div>

    <% if (request.getAttribute("message") != null) { %>
    <div class="message success"><%= request.getAttribute("message") %></div>
    <% } %>
    <% if (request.getAttribute("error") != null) { %>
    <div class="message error"><%= request.getAttribute("error") %></div>
    <% } %>

    <%
      List<User> users = (List<User>) request.getAttribute("users");
      PaginationHelper.PageInfo pageInfo = (PaginationHelper.PageInfo) request.getAttribute("pageInfo");
      User currentUser = (User) session.getAttribute("user");

      if (users != null && !users.isEmpty()) {
    %>

    <table class="user-table">
      <thead>
      <tr><th>ID</th><th>Username</th><th>Email</th><th>Роль</th><th>Подтвержден</th><th>Действия</th></tr>
      </thead>
      <tbody>
      <% for (User user : users) { %>
      <tr>
        <td><%= user.getId() %></td>
        <td><%= user.getUsername() %></td>
        <td><%= user.getEmail() %></td>
        <td><%= user.getRole() %></td>
        <td><%= user.isVerified() ? "✓ Да" : "✗ Нет" %></td>
        <td>
          <% if (user.getId() != currentUser.getId()) { %>
          <form action="${pageContext.request.contextPath}/auth/deleteUser" method="post" style="display:inline">
            <input type="hidden" name="id" value="<%= user.getId() %>">
            <button type="submit" class="btn-danger" onclick="return confirm('Удалить?')">🗑️</button>
          </form>
          <% } else { %>
          <span style="color:#999;">Текущий</span>
          <% } %>
        </td>
      </tr>
      <% } %>
      </tbody>
    </table>

    <!-- Пагинация -->
    <div class="pagination">
      <% if (pageInfo.hasPrevious()) { %>
      <a href="?page=<%= pageInfo.getPreviousPage() %>&size=<%= pageInfo.getPageSize() %>">« Пред.</a>
      <% } %>

      <% for (int p : pageInfo.getPageNumbers(10)) { %>
      <% if (p == pageInfo.getCurrentPage()) { %>
      <span class="active"><%= p %></span>
      <% } else { %>
      <a href="?page=<%= p %>&size=<%= pageInfo.getPageSize() %>"><%= p %></a>
      <% } %>
      <% } %>

      <% if (pageInfo.hasNext()) { %>
      <a href="?page=<%= pageInfo.getNextPage() %>&size=<%= pageInfo.getPageSize() %>">След. »</a>
      <% } %>
    </div>

    <p style="margin-top: 15px; text-align: center;">
      Всего: <%= pageInfo.getTotalItems() %> пользователей |
      Страница <%= pageInfo.getCurrentPage() %> из <%= pageInfo.getTotalPages() %>
    </p>

    <% } else { %>
    <div class="message info">Пользователи не найдены.</div>
    <% } %>
  </div>
</div>
</body>
</html>