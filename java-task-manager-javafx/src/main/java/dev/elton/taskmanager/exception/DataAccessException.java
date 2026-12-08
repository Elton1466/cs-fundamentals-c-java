package dev.elton.taskmanager.exception;

/**
 * Unchecked persistence exception wrapping database and mapping failures.
 */
public class DataAccessException extends RuntimeException {

    public DataAccessException(String message, Throwable cause) {
        super(message, cause);
    }

    public DataAccessException(String message) {
        super(message);
    }
}
