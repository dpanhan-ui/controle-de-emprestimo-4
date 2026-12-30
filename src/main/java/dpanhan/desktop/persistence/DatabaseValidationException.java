package dpanhan.desktop.persistence;

public final class DatabaseValidationException extends Exception {
    public DatabaseValidationException(String message) {
        super(message);
    }

    public DatabaseValidationException(String message, Throwable cause) {
        super(message, cause);
    }
}
