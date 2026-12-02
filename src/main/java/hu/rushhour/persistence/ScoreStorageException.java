package hu.rushhour.persistence;

/** Unchecked wrapper for database problems. */
public class ScoreStorageException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public ScoreStorageException(String message) {
        super(message);
    }

    public ScoreStorageException(String message, Throwable cause) {
        super(message, cause);
    }
}
