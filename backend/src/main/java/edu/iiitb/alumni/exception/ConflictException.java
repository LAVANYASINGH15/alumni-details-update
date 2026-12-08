package edu.iiitb.alumni.exception;

/** Maps to HTTP 409 (duplicates, record still in use, ...). */
public class ConflictException extends RuntimeException {
    public ConflictException(String message) {
        super(message);
    }
}
