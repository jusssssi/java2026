package com.example.demo_lab2_2.util;

import java.text.MessageFormat;
import java.util.Locale;
import java.util.ResourceBundle;

public class MessageResource {

    private static final String BASE_NAME = "messages";

    public static String getMessage(String key, Locale locale) {
        if (locale == null) {
            locale = new Locale("ru", "RU");
        }
        try {
            ResourceBundle bundle = ResourceBundle.getBundle(BASE_NAME, locale);
            return bundle.getString(key);
        } catch (Exception e) {
            return key;
        }
    }

    public static String getMessage(String key, Locale locale, Object... args) {
        String pattern = getMessage(key, locale);
        try {
            return MessageFormat.format(pattern, args);
        } catch (Exception e) {
            return pattern;
        }
    }
}