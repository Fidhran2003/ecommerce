package com.fidhran.ecommerce.exception;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * Standard API error response.
 */
public class ApiError {

    private Instant timestamp = Instant.now();
    private int status;
    private String error;        // e.g. "Bad Request"
    private String message;      // human message
    private String path;         // request path (optional)
    private List<String> details = new ArrayList<>();

    public ApiError() {}

    public ApiError(int status, String error, String message, String path) {
        this.status = status;
        this.error = error;
        this.message = message;
        this.path = path;
    }

    // getters / setters
    public Instant getTimestamp() { return timestamp; }
    public void setTimestamp(Instant timestamp) { this.timestamp = timestamp; }

    public int getStatus() { return status; }
    public void setStatus(int status) { this.status = status; }

    public String getError() { return error; }
    public void setError(String error) { this.error = error; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public String getPath() { return path; }
    public void setPath(String path) { this.path = path; }

    public List<String> getDetails() { return details; }
    public void setDetails(List<String> details) { this.details = details; }

    public void addDetail(String detail) {
        this.details.add(detail);
    }
}

