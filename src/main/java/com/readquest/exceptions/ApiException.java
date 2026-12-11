package com.readquest.exceptions;

import org.springframework.http.HttpStatus;
import java.util.List;
import java.util.Map;

public class ApiException extends RuntimeException {
    private final HttpStatus status;
    private final Map<String, String> errors;
    private final List<String> linkedBooks;

    public ApiException(HttpStatus status, String message, Map<String, String> errors, List<String> linkedBooks) {
        super(message);
        this.status = status;
        this.errors = errors == null ? Map.of() : errors;
        this.linkedBooks = linkedBooks == null ? List.of() : linkedBooks;
    }
    public HttpStatus getStatus() { return status; }
    public Map<String, String> getErrors() { return errors; }
    public List<String> getLinkedBooks() { return linkedBooks; }
    public static ApiException notFound(String type, Long id) {
        return new ApiException(HttpStatus.NOT_FOUND, type + " not found: " + id, Map.of(), List.of());
    }
    public static ApiException conflict(String message) {
        return new ApiException(HttpStatus.CONFLICT, message, Map.of(), List.of());
    }
    public static ApiException field(String field, String message) {
        return new ApiException(HttpStatus.BAD_REQUEST, "Validation failed", Map.of(field, message), List.of());
    }
}