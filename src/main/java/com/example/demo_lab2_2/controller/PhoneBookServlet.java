package com.example.demo_lab2_2.controller;

import com.example.demo_lab2_2.dao.PhoneBookDAO;
import com.example.demo_lab2_2.model.PhoneEntry;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.util.List;

@WebServlet("/phonebook")
public class PhoneBookServlet extends HttpServlet {
    private static final Logger logger = LogManager.getLogger(PhoneBookServlet.class);
    private PhoneBookDAO phoneBookDAO;

    @Override
    public void init() {
        phoneBookDAO = new PhoneBookDAO();
        logger.info("🚀 PhoneBookServlet инициализирован");
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String action = req.getParameter("action");
        logger.info("GET запрос с action: {}", action);

        if ("search".equals(action)) {
            search(req, resp);
        } else if ("edit".equals(action)) {
            showEditForm(req, resp);
        } else {
            listAll(req, resp);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String action = req.getParameter("action");
        logger.info("POST запрос с action: {}", action);

        switch (action) {
            case "add":
                addEntry(req, resp);
                break;
            case "update":
                updateEntry(req, resp);
                break;
            case "delete":
                deleteEntry(req, resp);
                break;
            default:
                resp.sendRedirect(req.getContextPath() + "/phonebook");
        }
    }

    private void listAll(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        List<PhoneEntry> entries = phoneBookDAO.getAllEntries();
        req.setAttribute("entries", entries);
        req.setAttribute("entryCount", entries.size());
        logger.debug("Отображение списка из {} записей", entries.size());

        req.getRequestDispatcher("/pages/phonebook.jsp").forward(req, resp);
    }

    private void search(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String lastName = req.getParameter("lastName");
        logger.info("Поиск по фамилии: {}", lastName);

        List<PhoneEntry> entries = phoneBookDAO.searchByLastName(lastName);
        req.setAttribute("entries", entries);
        req.setAttribute("searchTerm", lastName);
        req.setAttribute("entryCount", entries.size());

        req.getRequestDispatcher("/pages/phonebook.jsp").forward(req, resp);
    }

    private void showEditForm(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        int id = Integer.parseInt(req.getParameter("id"));
        PhoneEntry entry = phoneBookDAO.getEntryById(id);

        req.setAttribute("entry", entry);
        req.setAttribute("action", "update");

        req.getRequestDispatcher("/pages/phonebook-form.jsp").forward(req, resp);
    }

    private void addEntry(HttpServletRequest req, HttpServletResponse resp)
            throws IOException {

        String lastName = req.getParameter("lastName");
        String phoneNumber = req.getParameter("phoneNumber");

        logger.info("Добавление записи: {} - {}", lastName, phoneNumber);

        PhoneEntry entry = new PhoneEntry();
        entry.setLastName(lastName);
        entry.setPhoneNumber(phoneNumber);

        boolean success = phoneBookDAO.addPhoneEntry(entry);

        if (success) {
            req.getSession().setAttribute("message", "Запись успешно добавлена!");
            logger.info("Запись добавлена с ID: {}", entry.getId());
        } else {
            req.getSession().setAttribute("error", "Ошибка при добавлении записи!");
            logger.error("Ошибка при добавлении записи");
        }

        resp.sendRedirect(req.getContextPath() + "/phonebook");
    }

    private void updateEntry(HttpServletRequest req, HttpServletResponse resp)
            throws IOException {

        int id = Integer.parseInt(req.getParameter("id"));
        String lastName = req.getParameter("lastName");
        String phoneNumber = req.getParameter("phoneNumber");

        logger.info("Обновление записи ID {}: {} - {}", id, lastName, phoneNumber);

        PhoneEntry entry = new PhoneEntry(id, lastName, phoneNumber);
        boolean success = phoneBookDAO.updateEntry(entry);

        if (success) {
            req.getSession().setAttribute("message", "Запись успешно обновлена!");
            logger.info("Запись обновлена");
        } else {
            req.getSession().setAttribute("error", "Ошибка при обновлении записи!");
            logger.error("Ошибка при обновлении записи");
        }

        resp.sendRedirect(req.getContextPath() + "/phonebook");
    }

    private void deleteEntry(HttpServletRequest req, HttpServletResponse resp)
            throws IOException {

        int id = Integer.parseInt(req.getParameter("id"));
        logger.info("Удаление записи ID: {}", id);

        boolean success = phoneBookDAO.deleteEntry(id);

        if (success) {
            req.getSession().setAttribute("message", "Запись успешно удалена!");
            logger.info("Запись удалена");
        } else {
            req.getSession().setAttribute("error", "Ошибка при удалении записи!");
            logger.error("Ошибка при удалении записи");
        }

        resp.sendRedirect(req.getContextPath() + "/phonebook");
    }

    @Override
    public void destroy() {
        logger.info("🛑 PhoneBookServlet остановлен");
    }
}