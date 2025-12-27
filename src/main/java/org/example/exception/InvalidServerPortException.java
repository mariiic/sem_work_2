package org.example.exception;

public class InvalidServerPortException extends RuntimeException {
    public InvalidServerPortException() {
        super("Этот порт уже занят");
    }
}
