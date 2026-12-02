package hu.rushhour.persistence;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/** Score table kept in a (H2) database through plain JDBC. */
public class JdbcScoreRepository implements ScoreRepository {

    private final String url;

    public JdbcScoreRepository(String url) {
        this.url = url;
        try (Connection c = connect(); Statement s = c.createStatement()) {
            s.execute("CREATE TABLE IF NOT EXISTS players ("
                    + "name VARCHAR(100) PRIMARY KEY, wins INT NOT NULL DEFAULT 0)");
        } catch (SQLException e) {
            throw new ScoreStorageException("Cannot open the score database: " + e.getMessage(), e);
        }
    }

    @Override
    public void recordResult(String winner, String loser) {
        try (Connection c = connect()) {
            ensurePlayer(c, winner);
            ensurePlayer(c, loser);
            try (PreparedStatement ps = c.prepareStatement("UPDATE players SET wins = wins + 1 WHERE name = ?")) {
                ps.setString(1, winner);
                ps.executeUpdate();
            }
        } catch (SQLException e) {
            throw new ScoreStorageException("Cannot save the result: " + e.getMessage(), e);
        }
    }

    @Override
    public List<ScoreEntry> highScores() {
        List<ScoreEntry> table = new ArrayList<>();
        try (Connection c = connect();
                Statement s = c.createStatement();
                ResultSet rs = s.executeQuery("SELECT name, wins FROM players ORDER BY wins DESC, name ASC")) {
            while (rs.next()) {
                table.add(new ScoreEntry(rs.getString("name"), rs.getInt("wins")));
            }
        } catch (SQLException e) {
            throw new ScoreStorageException("Cannot read the high scores: " + e.getMessage(), e);
        }
        return table;
    }

    private Connection connect() throws SQLException {
        return DriverManager.getConnection(url);
    }

    private static void ensurePlayer(Connection c, String name) throws SQLException {
        try (PreparedStatement q = c.prepareStatement("SELECT 1 FROM players WHERE name = ?")) {
            q.setString(1, name);
            try (ResultSet rs = q.executeQuery()) {
                if (rs.next()) {
                    return;
                }
            }
        }
        try (PreparedStatement i = c.prepareStatement("INSERT INTO players (name, wins) VALUES (?, 0)")) {
            i.setString(1, name);
            i.executeUpdate();
        }
    }
}
