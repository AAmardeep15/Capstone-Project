package com.fincrime.detection.exception;

/**
 * Re-exporting as application-level exception to avoid Spring import.
 */
public class IllegalArgumentException extends RuntimeException {
    public IllegalArgumentException(String message) {
        super(message);
    }
}
