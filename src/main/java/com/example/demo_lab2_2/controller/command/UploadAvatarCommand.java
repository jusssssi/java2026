package com.example.demo_lab2_2.controller.command;

import com.example.demo_lab2_2.exception.CustomServletException;
import com.example.demo_lab2_2.model.User;
import com.example.demo_lab2_2.service.UserService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.File;
import java.io.IOException;
import java.util.UUID;

public class UploadAvatarCommand implements Command {
    private static final Logger logger = LogManager.getLogger(UploadAvatarCommand.class);
    private final UserService userService;
    private static final String AVATAR_UPLOAD_DIR = "uploads/avatars";

    public UploadAvatarCommand() {
        this.userService = new UserService();
    }

    @Override
    public String execute(HttpServletRequest request, HttpServletResponse response) throws CustomServletException {
        logger.info("=== Загрузка аватара ===");

        User currentUser = (User) request.getSession().getAttribute("user");
        if (currentUser == null) {
            logger.warn("Пользователь не авторизован");
            return "redirect:" + request.getContextPath() + "/auth/showLogin";
        }

        try {
            Part filePart = request.getPart("avatar");

            if (filePart == null || filePart.getSize() == 0) {
                request.setAttribute("error", "Файл не выбран");
                return "redirect:" + request.getContextPath() + "/auth/showProfile";
            }

            if (filePart.getSize() > 5 * 1024 * 1024) {
                request.setAttribute("error", "Файл слишком большой. Максимум 5MB");
                return "redirect:" + request.getContextPath() + "/auth/showProfile";
            }

            String contentType = filePart.getContentType();
            if (contentType == null || !contentType.startsWith("image/")) {
                request.setAttribute("error", "Можно загружать только изображения");
                return "redirect:" + request.getContextPath() + "/auth/showProfile";
            }

            // Получаем абсолютный путь к папке приложения
            String appPath = request.getServletContext().getRealPath("");
            String uploadPath = appPath + File.separator + AVATAR_UPLOAD_DIR;

            logger.info("Путь для сохранения: {}", uploadPath);

            File uploadDir = new File(uploadPath);
            if (!uploadDir.exists()) {
                boolean created = uploadDir.mkdirs();
                logger.info("Директория создана: {}", created);
            }

            String fileExtension = getFileExtension(filePart.getSubmittedFileName());
            String fileName = UUID.randomUUID().toString() + fileExtension;
            String filePath = uploadPath + File.separator + fileName;

            // Сохраняем файл
            filePart.write(filePath);
            logger.info("Файл сохранён: {}", filePath);

            // Удаляем старый аватар
            String oldAvatarPath = currentUser.getAvatar();
            if (oldAvatarPath != null && !oldAvatarPath.isEmpty()) {
                String oldFullPath = appPath + File.separator + oldAvatarPath;
                File oldFile = new File(oldFullPath);
                if (oldFile.exists() && oldFile.isFile()) {
                    oldFile.delete();
                    logger.info("Удалён старый аватар: {}", oldAvatarPath);
                }
            }

            // Сохраняем путь в БД (относительный путь)
            String avatarPath = AVATAR_UPLOAD_DIR + "/" + fileName;
            userService.updateAvatar(currentUser.getId(), avatarPath);
            logger.info("Путь сохранён в БД: {}", avatarPath);

            // Обновляем пользователя в сессии
            currentUser.setAvatar(avatarPath);
            request.getSession().setAttribute("user", currentUser);
            request.setAttribute("message", "Аватар успешно загружен!");

        } catch (IOException | ServletException e) {
            logger.error("Ошибка при загрузке аватара", e);
            request.setAttribute("error", "Ошибка при загрузке файла");
        }

        return "redirect:" + request.getContextPath() + "/auth/showProfile";
    }

    private String getFileExtension(String fileName) {
        if (fileName == null || !fileName.contains(".")) {
            return ".jpg";
        }
        return fileName.substring(fileName.lastIndexOf("."));
    }
}