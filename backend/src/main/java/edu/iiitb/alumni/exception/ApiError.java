package edu.iiitb.alumni.exception;

import java.time.Instant;
import java.util.Map;

/** Uniform JSON error body returned for every failure. */
public record ApiError(Instant timestamp, int status, String error, String message,
                       Map<String, String> fieldErrors, String path) {
}
