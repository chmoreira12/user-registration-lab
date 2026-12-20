package com.chmoreira.userservice.exception;

public class DuplicateEmailException extends RuntimeException {
    public DuplicateEmailException() {
        super("E-mail já cadastrado.");
    }
}
