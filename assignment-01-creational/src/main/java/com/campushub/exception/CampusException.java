package com.campushub.exception;

import org.springframework.http.HttpStatus;
import java.util.Map;

public final class CampusException extends RuntimeException {
    private final HttpStatus status;
    private final String code;
    private final Map<String, String> fields;

    public CampusException(HttpStatus status, String code, String message, Map<String, String> fields) {
        super(message);
        this.status = status;
        this.code = code;
        this.fields = Map.copyOf(fields);
    }

    public HttpStatus status() { return status; }
    public String code() { return code; }
    public Map<String, String> fields() { return fields; }

    public static CampusException incomplete(String task) {
        return new CampusException(HttpStatus.NOT_IMPLEMENTED, task,
                "Not implemented yet — complete task " + task + ".", Map.of());
    }

    public static CampusException missing(String resource, long id) {
        return new CampusException(HttpStatus.NOT_FOUND, "NOT_FOUND",
                resource + " " + id + " was not found.", Map.of());
    }

    public static CampusException invalid(String field, String message) {
        return new CampusException(HttpStatus.BAD_REQUEST, "INVALID_REQUEST", message, Map.of(field, message));
    }

    public static CampusException rule(HttpStatus status, String code, String field, String message) {
        return new CampusException(status, code, message, Map.of(field, message));
    }
}
