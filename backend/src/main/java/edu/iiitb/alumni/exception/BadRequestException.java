package edu.iiitb.alumni.exception;

/** Maps to HTTP 400. Optionally names the form field the message belongs to. */
public class BadRequestException extends RuntimeException {
    private final String field;

    public BadRequestException(String message) {
        this(null, message);
    }

    public BadRequestException(String field, String message) {
        super(message);
        this.field = field;
    }

    public String getField() {
        return field;
    }
}
