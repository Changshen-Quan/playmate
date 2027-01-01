package com.playmate.controllers;

import com.playmate.exceptions.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> handleArgumentExceptionErrors(
            MethodArgumentNotValidException exception
    ) {
        var errors = new HashMap<String, String>();

        exception.getBindingResult().getFieldErrors().forEach(error ->
                errors.put(error.getField(), error.getDefaultMessage()));

        return ResponseEntity.badRequest().body(errors);
    }

    @ExceptionHandler(DuplicateEmailException.class)
    public ResponseEntity<Map<String, String>> handleDuplicateEmailException(
            DuplicateEmailException exception
    ) {
        return ResponseEntity.status(HttpStatus.CONFLICT).
                body(Map.of("email", exception.getMessage()));
    }

    @ExceptionHandler(InvalidSortException.class)
    public ResponseEntity<Map<String, String>> handleInvalidSortException(
            InvalidSortException exception
    ) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).
                body(Map.of("sort", exception.getMessage()));
    }

    @ExceptionHandler(EventNotFoundException.class)
    public ResponseEntity<Map<String, String>> handleEventNotFoundExcerption(
            EventNotFoundException exception
    ) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).
                body(Map.of("error", exception.getMessage()));
    }

    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<Map<String, String>> handleUserNotFoundExcerption(
            UserNotFoundException exception
    ) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).
                body(Map.of("error", exception.getMessage()));
    }

    @ExceptionHandler(DuplicateRegistrationException.class)
    public ResponseEntity<Map<String, String>> handleDuplicatedRegistrationException(
            DuplicateRegistrationException exception
    ) {
        return ResponseEntity.status(HttpStatus.CONFLICT).
                body(Map.of("error", exception.getMessage()));
    }

    @ExceptionHandler(RegistrationNotFoundException.class)
    public ResponseEntity<Map<String, String>> handleRegistrationNotFoundException(
            RegistrationNotFoundException exception
    ) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).
                body(Map.of("error", exception.getMessage()));
    }
}
