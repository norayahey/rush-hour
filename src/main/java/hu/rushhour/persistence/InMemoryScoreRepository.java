package hu.rushhour.persistence;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Fallback used when the database cannot be opened: scores live only until the program ends. */
public class InMemoryScoreRepository implements ScoreRepository {

    private final Map<String, Integer> wins = new HashMap<>();

    @Override
    public void recordResult(String winner, String loser) {
        wins.merge(winner, 1, Integer::sum);
        wins.putIfAbsent(loser, 0);
    }

    @Override
    public List<ScoreEntry> highScores() {
        return wins.entrySet().stream()
                .map(e -> new ScoreEntry(e.getKey(), e.getValue()))
                .sorted(Comparator.comparingInt(ScoreEntry::wins).reversed().thenComparing(ScoreEntry::name))
                .toList();
    }
}
