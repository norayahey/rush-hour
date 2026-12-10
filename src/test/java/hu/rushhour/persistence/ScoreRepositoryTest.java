package hu.rushhour.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class ScoreRepositoryTest {

    private static void exercise(ScoreRepository repo) {
        assertTrue(repo.highScores().isEmpty());
        repo.recordResult("Nora", "Computer");
        repo.recordResult("Nora", "Computer");
        repo.recordResult("Computer", "Nora");
        assertEquals(List.of(new ScoreEntry("Nora", 2), new ScoreEntry("Computer", 1)), repo.highScores());
    }

    @Test
    void jdbcRepositoryCountsWins() {
        exercise(new JdbcScoreRepository("jdbc:h2:mem:" + UUID.randomUUID() + ";DB_CLOSE_DELAY=-1"));
    }

    @Test
    void inMemoryRepositoryCountsWins() {
        exercise(new InMemoryScoreRepository());
    }

    @Test
    void jdbcRepositoryReportsConnectionProblems() {
        assertThrows(ScoreStorageException.class, () -> new JdbcScoreRepository("jdbc:nonexistent:foo"));
    }

    @Test
    void scoreEntryValidates() {
        assertThrows(IllegalArgumentException.class, () -> new ScoreEntry(" ", 0));
        assertThrows(IllegalArgumentException.class, () -> new ScoreEntry("Nora", -1));
    }
}
