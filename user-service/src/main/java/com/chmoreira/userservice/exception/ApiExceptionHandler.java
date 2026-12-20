package com.chmoreira.userservice.exception;

import com.chmoreira.userservice.security.Credentials.PasswordTooLongException;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ApiExceptionHandler {
    @ExceptionHandler({MethodArgumentNotValidException.class, HttpMessageNotReadableException.class})
    ProblemDetail invalidInput() {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Confira os campos enviados.");
    }

    @ExceptionHandler(PasswordTooLongException.class)
    ProblemDetail longPassword() {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Senha acima de 72 bytes.");
    }

    @ExceptionHandler(UserNotFoundException.class)
    ProblemDetail missing(UserNotFoundException error) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, error.getMessage());
    }

    @ExceptionHandler(DuplicateEmailException.class)
    ProblemDetail duplicate(DuplicateEmailException error) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, error.getMessage());
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    ProblemDetail concurrentRegistration(DataIntegrityViolationException error) {
        if (error.getCause() instanceof ConstraintViolationException violation
                && "uk_users_email".equals(violation.getConstraintName())) {
            return duplicate(new DuplicateEmailException());
        }
        throw error;
    }

    @ExceptionHandler(BadCredentialsException.class)
    ProblemDetail unauthorized() {
        return ProblemDetail.forStatusAndDetail(HttpStatus.UNAUTHORIZED, "Credenciais inválidas.");
    }
}
