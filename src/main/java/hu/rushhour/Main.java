package hu.rushhour;

import hu.rushhour.game.Game;
import hu.rushhour.io.LevelFormatException;
import hu.rushhour.io.LevelTextStore;
import hu.rushhour.logic.ComputerPlayer;
import hu.rushhour.logic.DefaultLevel;
import hu.rushhour.logic.Level;
import hu.rushhour.persistence.InMemoryScoreRepository;
import hu.rushhour.persistence.JdbcScoreRepository;
import hu.rushhour.persistence.ScoreRepository;
import hu.rushhour.persistence.ScoreStorageException;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Random;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Application entry point: wires everything together and hands over to {@link Game#start()}. */
public final class Main {

    private static final Logger LOG = LoggerFactory.getLogger(Main.class);
    private static final String DEFAULT_BOARD_FILE = "board.txt";
    private static final String DB_URL = "jdbc:h2:./data/rushhour";

    private Main() {
    }

    public static void main(String[] args) {
        Path file = Path.of(args.length > 0 ? args[0] : DEFAULT_BOARD_FILE);
        Level level = loadLevel(file);
        ScoreRepository scores = openScores();
        BufferedReader in = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8));
        new Game(in, System.out, level, new ComputerPlayer(new Random()), scores).start();
    }

    private static Level loadLevel(Path file) {
        if (!Files.exists(file)) {
            System.out.println("Board file '" + file + "' not found, using the built-in board.");
            return DefaultLevel.create();
        }
        try {
            return new LevelTextStore().read(file);
        } catch (IOException | LevelFormatException e) {
            LOG.warn("Cannot load {}", file, e);
            System.out.println("Cannot load '" + file + "' (" + e.getMessage() + "), using the built-in board.");
            return DefaultLevel.create();
        }
    }

    private static ScoreRepository openScores() {
        try {
            return new JdbcScoreRepository(DB_URL);
        } catch (ScoreStorageException e) {
            LOG.warn("Database unavailable", e);
            System.out.println("Warning: database unavailable, scores are kept only until the program ends.");
            return new InMemoryScoreRepository();
        }
    }
}
