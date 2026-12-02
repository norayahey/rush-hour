package hu.rushhour.io;

import java.io.Serial;

/** Thrown when a board / game-state file is malformed. */
public class LevelFormatException extends Exception {

    @Serial
    private static final long serialVersionUID = 1L;

    public LevelFormatException(String message) {
        super(message);
    }

    public LevelFormatException(String message, Throwable cause) {
        super(message, cause);
    }
}
