package hu.rushhour.persistence;

/** One row of the high score table (value object). */
public record ScoreEntry(String name, int wins) {

    public ScoreEntry {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Player name must not be blank");
        }
        if (wins < 0) {
            throw new IllegalArgumentException("Wins must not be negative");
        }
    }
}
