package com.example.demo_lab2_2.controller.command;

import com.example.demo_lab2_2.exception.CustomServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.net.URLEncoder;

public class DownloadAvatarCommand implements Command {
    private static final Logger logger = LogManager.getLogger(DownloadAvatarCommand.class);

    @Override
    public String execute(HttpServletRequest request, HttpServletResponse response) throws CustomServletException {
        String avatarPath = request.getParameter("path");

        logger.info("=== DownloadAvatarCommand ===");
        logger.info("Запрошен путь: {}", avatarPath);

        if (avatarPath == null || avatarPath.isEmpty()) {
            logger.warn("Путь к аватару не указан");
            return null;
        }

        // Защита от path traversal
        if (avatarPath.contains("..") || avatarPath.contains(":\\")) {
            logger.warn("Попытка path traversal: {}", avatarPath);
            return null;
        }

        try {
            String appPath = request.getServletContext().getRealPath("");
            String fullPath = appPath + File.separator + avatarPath;

            logger.info("Полный путь: {}", fullPath);

            File file = new File(fullPath);

            logger.info("Файл существует: {}", file.exists());
            logger.info("Файл читаем: {}", file.canRead());

            if (!file.exists() || !file.canRead()) {
                logger.error("Файл не найден или не читаем: {}", fullPath);
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                return null;
            }

            // Определяем MIME тип
            String mimeType = request.getServletContext().getMimeType(fullPath);
            if (mimeType == null || !mimeType.startsWith("image/")) {
                mimeType = "image/jpeg";
            }

            response.setContentType(mimeType);
            response.setContentLength((int) file.length());
            response.setHeader("Content-Disposition", "inline; filename=\"" + URLEncoder.encode(file.getName(), "UTF-8") + "\"");
            response.setHeader("Cache-Control", "max-age=3600");

            // Отправляем файл
            try (FileInputStream fis = new FileInputStream(file);
                 OutputStream os = response.getOutputStream()) {

                byte[] buffer = new byte[8192];
                int bytesRead;
                while ((bytesRead = fis.read(buffer)) != -1) {
                    os.write(buffer, 0, bytesRead);
                }
                os.flush();
                logger.info("Файл успешно отправлен: {}", file.getName());
            }

        } catch (IOException e) {
            logger.error("Ошибка при выгрузке аватара", e);
        }

        return null;
    }
}