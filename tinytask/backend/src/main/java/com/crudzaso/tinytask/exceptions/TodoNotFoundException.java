package com.crudzaso.tinytask.exceptions;

// Esta es una excepción de 'runtime' (no chequeada)
public class TodoNotFoundException extends RuntimeException {
    public TodoNotFoundException(String message) {
        super(message);
    }
}