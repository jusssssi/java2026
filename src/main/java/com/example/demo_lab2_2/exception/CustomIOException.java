package com.example.demo_lab2_2.exception;

public class CustomIOException extends Exception {
    public CustomIOException(String message) {
        super(message);
    }

    public CustomIOException(String message, Throwable cause) {
        super(message, cause);
    }
}