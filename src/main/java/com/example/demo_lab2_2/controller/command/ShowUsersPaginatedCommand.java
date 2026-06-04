package com.example.demo_lab2_2.controller.command;

import com.example.demo_lab2_2.exception.CustomServletException;
import com.example.demo_lab2_2.model.User;
import com.example.demo_lab2_2.repository.UserRepository;
import com.example.demo_lab2_2.util.PaginationHelper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.List;

public class ShowUsersPaginatedCommand implements Command {
    private static final Logger logger = LogManager.getLogger(ShowUsersPaginatedCommand.class);
    private final UserRepository userRepository;
    private static final int DEFAULT_PAGE_SIZE = 10;

    public ShowUsersPaginatedCommand() {
        this.userRepository = new UserRepository();
    }

    @Override
    public String execute(HttpServletRequest request, HttpServletResponse response) throws CustomServletException {
        logger.info("Показ списка пользователей (с пагинацией)");

        HttpSession session = request.getSession();
        User currentUser = (User) session.getAttribute("user");

        if (currentUser == null || !"ADMIN".equals(currentUser.getRole())) {
            logger.warn("Доступ запрещен");
            request.setAttribute("error", "Доступ запрещен. Требуются права администратора.");
            return "/pages/login.jsp";
        }

        // Получаем параметры пагинации
        int page = 1;
        int pageSize = DEFAULT_PAGE_SIZE;

        try {
            String pageParam = request.getParameter("page");
            if (pageParam != null && !pageParam.isEmpty()) {
                page = Integer.parseInt(pageParam);
            }

            String sizeParam = request.getParameter("size");
            if (sizeParam != null && !sizeParam.isEmpty()) {
                pageSize = Integer.parseInt(sizeParam);
                if (pageSize > 50) pageSize = 50;
                if (pageSize < 5) pageSize = 5;
            }
        } catch (NumberFormatException e) {
            logger.warn("Неверный параметр пагинации");
        }

        int totalUsers = userRepository.getTotalUsersCount();
        int totalPages = userRepository.getTotalPages(pageSize);

        // Корректируем страницу
        if (page < 1) page = 1;
        if (page > totalPages && totalPages > 0) page = totalPages;

        List<User> users = userRepository.findAllPaginated(page, pageSize);

        PaginationHelper.PageInfo pageInfo = PaginationHelper.createPageInfo(page, totalPages, pageSize, totalUsers);

        request.setAttribute("users", users);
        request.setAttribute("pageInfo", pageInfo);
        request.setAttribute("currentPage", page);
        request.setAttribute("pageSize", pageSize);

        return "/pages/admin/users_paginated.jsp";
    }
}