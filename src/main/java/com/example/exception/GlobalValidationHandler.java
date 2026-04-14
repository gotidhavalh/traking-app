package com.example.exception;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.List;
import java.util.Map;

@RestControllerAdvice
public class GlobalValidationHandler {

    @ExceptionHandler(ConstraintViolationException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, Object> handleConstraintViolation(ConstraintViolationException ex) {
        List<String> errors = ex.getConstraintViolations()
                .stream()
                .map(ConstraintViolation::getMessage)
                .toList();

        return Map.of(
                "status", 400,
                "errors", errors,
                "timestamp", Instant.now().toString()
        );
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, Object> handleMissingParams(MissingServletRequestParameterException ex) {
        return Map.of(
                "status", 400,
                "errors", List.of("Missing parameter: " + ex.getParameterName()),
                "timestamp", Instant.now().toString()
        );
    }

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<Map<String, Object>> handleRuntimeException(RuntimeException ex) {
        // Keep missing-entity lookups from bubbling up as unhandled server errors.
        if (isMissingEntity(ex)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of(
                    "status", 404,
                    "errors", List.of("Requested entity was not found"),
                    "timestamp", Instant.now().toString()
            ));
        }

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                "status", 500,
                "errors", List.of("Unexpected error"),
                "timestamp", Instant.now().toString()
        ));
    }

    private boolean isMissingEntity(Throwable ex) {
        String message = ex.getMessage();
        return (message != null && message.contains("No row with the given identifier exists for entity"))
                || "EntityNotFoundException".equals(ex.getClass().getSimpleName())
                || "ObjectNotFoundException".equals(ex.getClass().getSimpleName());
    }
}
