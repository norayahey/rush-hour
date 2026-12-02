package hu.rushhour.persistence;

import java.util.List;

/** Stores player names and how many times they won. */
public interface ScoreRepository {

    /** Registers both players and adds one win to the winner. */
    void recordResult(String winner, String loser);

    /** Returns the players ordered by wins, the best first. */
    List<ScoreEntry> highScores();
}
