package com.example.waitlist.exception;
import org.springframework.http.HttpStatus;

/** Carries an API status and error code alongside an application error message. */
public class ApiException extends RuntimeException {
    private final HttpStatus status;
    private final String code;
    /**
     * Creates an application exception with its HTTP response metadata.
     *
     * @param status HTTP status for the response
     * @param code stable machine-readable error code
     * @param message human-readable error message
     */
    public ApiException(HttpStatus status, String code, String message) {
        super(message); this.status = status; this.code = code;
    }

    /** @return the HTTP status to use for this error */
    public HttpStatus status() { return status; }

    /** @return the stable API error code */
    public String code() { return code; }
}
