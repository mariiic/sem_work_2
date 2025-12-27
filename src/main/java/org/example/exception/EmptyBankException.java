package org.example.exception;

public class EmptyBankException extends RuntimeException {
    public EmptyBankException() {
        super("Bank is empty");
    }
}
