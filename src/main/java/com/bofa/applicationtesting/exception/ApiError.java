package com.bofa.applicationtesting.exception;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Simple error response payload returned by the global exception handler.
 */
public class ApiError {

    private LocalDateTime timestamp;
    private int status;
    private String error;
    private String message;
    private String path;
    private List<FieldValidationError> errors;

    public ApiError() {
        this.timestamp = LocalDateTime.now();
    }

    public ApiError(LocalDateTime timestamp, int status, String error, String message, String path) {
        this.timestamp = timestamp;
        this.status = status;
        this.error = error;
        this.message = message;
        this.path = path;
    }

    public ApiError(LocalDateTime timestamp, int status, String error, String message, String path, List<FieldValidationError> errors) {
        this(timestamp, status, error, message, path);
        this.errors = errors;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public int getStatus() {
        return status;
    }

    public String getError() {
        return error;
    }

    public String getMessage() {
        return message;
    }

    public String getPath() {
        return path;
    }

    public List<FieldValidationError> getErrors() {
        return errors;
    }

    public static class FieldValidationError {
        private String field;
        private String message;

        public FieldValidationError() {}

        public FieldValidationError(String field, String message) {
            this.field = field;
            this.message = message;
        }

        public String getField() {
            return field;
        }

        public String getMessage() {
            return message;
        }
    }
}

