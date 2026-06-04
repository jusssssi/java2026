package com.example.demo_lab2_2.service;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import jakarta.mail.*;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import java.util.Properties;

public class EmailService {
    private static final Logger logger = LogManager.getLogger(EmailService.class);

    // =============================================
    // НАСТРОЙТЕ ЭТИ ПАРАМЕТРЫ ДЛЯ ОТПРАВКИ ПИСЕМ
    // =============================================
    private static final String SMTP_HOST = "smtp.gmail.com";
    private static final String SMTP_PORT = "587";
    private static final String FROM_EMAIL = "ula93620@gmail.com";     // ← ЗАМЕНИТЕ
    private static final String FROM_PASSWORD = "rvtr enbw uhka zcye"; // ← ЗАМЕНИТЕ
    // =============================================

    public static void sendVerificationEmail(String toEmail, String username, String token) {
        // Проверка, что настройки заполнены
        if (FROM_EMAIL == null || FROM_EMAIL.isEmpty() || FROM_PASSWORD == null || FROM_PASSWORD.isEmpty()) {
            logger.error("Email не настроен! Укажите свои данные в EmailService.java");
            // Запасной вариант - выводим ссылку в консоль
            String link = "http://localhost:8080/auth/verify?token=" + token;
            logger.info("Ссылка для подтверждения: {}", link);
            return;
        }

        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.host", SMTP_HOST);
        props.put("mail.smtp.port", SMTP_PORT);

        Session session = Session.getInstance(props, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(FROM_EMAIL, FROM_PASSWORD);
            }
        });

        try {
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(FROM_EMAIL));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(toEmail));
            message.setSubject("Подтверждение регистрации в Userbook");

            String verificationLink = "http://localhost:8080/auth/verify?token=" + token;

            String htmlContent = buildEmailContent(username, verificationLink);
            message.setContent(htmlContent, "text/html; charset=utf-8");

            Transport.send(message);
            logger.info("Письмо с подтверждением отправлено на {}", toEmail);

        } catch (MessagingException e) {
            logger.error("Ошибка при отправке письма: {}", e.getMessage());
            // Запасной вариант - выводим ссылку в консоль
            String link = "http://localhost:8080/auth/verify?token=" + token;
            logger.info("НЕ УДАЛОСЬ ОТПРАВИТЬ ПИСЬМО. ВРЕМЕННАЯ ССЫЛКА: {}", link);
        }
    }

    private static String buildEmailContent(String username, String verificationLink) {
        return """
            <!DOCTYPE html>
            <html>
            <head>
                <meta charset="UTF-8">
            </head>
            <body style="font-family: Arial, sans-serif;">
                <div style="max-width: 600px; margin: 0 auto; padding: 20px; border: 1px solid #ddd; border-radius: 10px;">
                    <h2 style="color: #667eea;">Добро пожаловать, %s!</h2>
                    <p>Спасибо за регистрацию в Userbook.</p>
                    <p>Для подтверждения вашего email адреса, пожалуйста, нажмите на ссылку ниже:</p>
                    <p style="text-align: center;">
                        <a href="%s" style="background-color: #667eea; color: white; padding: 10px 20px; text-decoration: none; border-radius: 5px; display: inline-block;">Подтвердить email</a>
                    </p>
                    <p>Или скопируйте ссылку в браузер:</p>
                    <p style="background-color: #f5f5f5; padding: 10px; word-break: break-all; font-size: 12px;">%s</p>
                    <p>Ссылка действительна в течение 24 часов.</p>
                    <hr>
                    <small style="color: #999;">Если вы не регистрировались на Userbook, просто проигнорируйте это письмо.</small>
                </div>
            </body>
            </html>
            """.formatted(username, verificationLink, verificationLink);
    }
}