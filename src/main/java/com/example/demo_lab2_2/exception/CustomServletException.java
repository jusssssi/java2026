package com.example.demo_lab2_2.exception;

public class CustomServletException extends Exception {
    public CustomServletException(String message) {
        super(message);
    }

    public CustomServletException(String message, Throwable cause) {
        super(message, cause);
    }
}