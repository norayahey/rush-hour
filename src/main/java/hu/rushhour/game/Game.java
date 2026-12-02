package hu.rushhour.game;

import hu.rushhour.io.LevelFormatException;
import hu.rushhour.io.LevelTextStore;
import hu.rushhour.io.SavedGame;
import hu.rushhour.io.XmlGameStateStore;
import hu.rushhour.logic.Board;
import hu.rushhour.logic.ComputerPlayer;
import hu.rushhour.logic.Level;
import hu.rushhour.model.Hero;
import hu.rushhour.model.Move;
import hu.rushhour.model.Orientation;
import hu.rushhour.model.Position;
import hu.rushhour.model.Vehicle;
import hu.rushhour.persistence.ScoreEntry;
import hu.rushhour.persistence.ScoreRepository;
import hu.rushhour.persistence.ScoreStorageException;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.OptionalInt;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Runs a whole game on the command line: {@link #start()} is the only entry point. */
public class Game {

    public static final String COMPUTER_NAME = "Computer";
    private static final Logger LOG = LoggerFactory.getLogger(Game.class);

    private enum Outcome { MOVED, WON, QUIT }

    private final BufferedReader in;
    private final PrintStream out;
    private final ComputerPlayer computer;
    private final ScoreRepository scores;
    private final LevelTextStore textStore = new LevelTextStore();
    private final XmlGameStateStore xmlStore = new XmlGameStateStore();
    private Level level;
    private String playerName = "Player";

    public Game(BufferedReader in, PrintStream out, Level level, ComputerPlayer computer, ScoreRepository scores) {
        this.in = in;
        this.out = out;
        this.level = level;
        this.computer = computer;
        this.scores = scores;
    }

    /** Plays one game: the human starts, then the players alternate until someone drives out (or quits). */
    public void start() {
        out.println("=== Rush Hour ===");
        playerName = askName();
        LOG.info("Game started, player: {}", playerName);
        printHelp();
        while (true) {
            printBoard();
            Outcome outcome = humanTurn();
            if (outcome == Outcome.QUIT) {
                out.println("Game aborted. Bye!");
                return;
            }
            if (outcome == Outcome.WON) {
                finish(playerName, COMPUTER_NAME);
                return;
            }
            if (computerTurn()) {
                finish(COMPUTER_NAME, playerName);
                return;
            }
        }
    }

    private String askName() {
        out.print("Enter your name: ");
        out.flush();
        String line = readLine();
        return line == null || line.isBlank() ? "Player" : line.trim();
    }

    private String readLine() {
        try {
            return in.readLine();
        } catch (IOException e) {
            LOG.error("Cannot read the input", e);
            return null;
        }
    }

    private Outcome humanTurn() {
        while (true) {
            out.print(playerName + "> ");
            out.flush();
            String line = readLine();
            if (line == null) {
                return Outcome.QUIT;
            }
            String[] tokens = line.trim().split("\\s+");
            String command = tokens[0].toLowerCase(Locale.ROOT);
            if (command.isEmpty()) {
                continue;
            }
            switch (command) {
                case "quit" -> {
                    return Outcome.QUIT;
                }
                case "help" -> printHelp();
                case "scores" -> printScores();
                case "save", "load", "savexml", "loadxml" -> fileCommand(command, tokens);
                default -> {
                    Outcome outcome = tryMove(tokens);
                    if (outcome != null) {
                        return outcome;
                    }
                }
            }
        }
    }

    private void fileCommand(String command, String[] tokens) {
        if (tokens.length != 2) {
            out.println("Usage: " + command + " <file>");
            return;
        }
        try {
            Path path = Path.of(tokens[1]);
            switch (command) {
                case "save" -> {
                    textStore.write(path, level);
                    out.println("Board saved to " + path);
                }
                case "load" -> {
                    level = textStore.read(path);
                    out.println("Board loaded.");
                    printBoard();
                }
                case "savexml" -> {
                    xmlStore.save(path, level, playerName);
                    out.println("Game saved to " + path);
                }
                default -> {
                    SavedGame saved = xmlStore.load(path);
                    level = saved.level();
                    playerName = saved.playerName().isBlank() ? playerName : saved.playerName();
                    out.println("Game loaded.");
                    printBoard();
                }
            }
        } catch (IOException | LevelFormatException | InvalidPathException e) {
            LOG.warn("File command {} failed: {}", command, e.getMessage());
            out.println("File error: " + e.getMessage());
        }
    }

    /** Returns the outcome of a valid move, or null (after printing why) if the input was not a legal move. */
    private Outcome tryMove(String[] tokens) {
        if (tokens.length != 2) {
            out.println("Unknown command. Type 'help'.");
            return null;
        }
        Board board = level.board();
        Hero hero = level.human();
        Position from;
        try {
            from = Position.parse(tokens[0]);
        } catch (IllegalArgumentException e) {
            out.println(e.getMessage());
            return null;
        }
        Optional<Vehicle> found = board.vehicleAt(from);
        if (found.isEmpty()) {
            out.println("There is no vehicle on " + from + ".");
            return null;
        }
        Vehicle vehicle = found.get();
        if ("exit".equalsIgnoreCase(tokens[1])) {
            return tryExit(board, hero, vehicle);
        }
        Position to;
        try {
            to = Position.parse(tokens[1]);
        } catch (IllegalArgumentException e) {
            out.println(e.getMessage());
            return null;
        }
        OptionalInt steps = stepsBetween(vehicle, from, to);
        if (steps.isEmpty()) {
            String axis = vehicle.orientation() == Orientation.HORIZONTAL
                    ? "horizontally (same row)" : "vertically (same column)";
            out.println("Vehicle " + vehicle.id() + " can only move " + axis + ".");
            return null;
        }
        if (!board.canSlide(vehicle.id(), steps.getAsInt())) {
            out.println("Illegal move: the path is blocked or leaves the board.");
            return null;
        }
        board.slide(vehicle.id(), steps.getAsInt());
        LOG.info("{} moved {} by {}", playerName, vehicle.id(), steps.getAsInt());
        out.println("You moved " + describe(vehicle, steps.getAsInt()) + ".");
        return Outcome.MOVED;
    }

    private Outcome tryExit(Board board, Hero hero, Vehicle vehicle) {
        if (vehicle.id() != hero.vehicleId()) {
            out.println("Only your own car (" + hero.vehicleId() + ") can leave the board.");
            return null;
        }
        if (!board.canExit(vehicle.id(), hero.exit())) {
            out.println("The way to the exit is not clear.");
            return null;
        }
        board.exit(vehicle.id(), hero.exit());
        return Outcome.WON;
    }

    private static OptionalInt stepsBetween(Vehicle vehicle, Position from, Position to) {
        if (vehicle.orientation() == Orientation.HORIZONTAL) {
            return from.row() == to.row() ? OptionalInt.of(to.col() - from.col()) : OptionalInt.empty();
        }
        return from.col() == to.col() ? OptionalInt.of(to.row() - from.row()) : OptionalInt.empty();
    }

    private static String describe(Vehicle vehicle, int steps) {
        String direction;
        if (vehicle.orientation() == Orientation.HORIZONTAL) {
            direction = steps > 0 ? "right" : "left";
        } else {
            direction = steps > 0 ? "down" : "up";
        }
        return vehicle.id() + " " + Math.abs(steps) + " step(s) " + direction;
    }

    /** Returns true if the computer won with this move. */
    private boolean computerTurn() {
        Board board = level.board();
        Hero hero = level.computer();
        Optional<Move> chosen = computer.chooseMove(board, hero);
        if (chosen.isEmpty()) {
            out.println("Computer has no legal move and passes.");
            return false;
        }
        Move move = chosen.get();
        if (move.exit()) {
            board.exit(move.vehicleId(), hero.exit());
            out.println("Computer drives " + move.vehicleId() + " off the board!");
            return true;
        }
        Vehicle vehicle = board.getVehicle(move.vehicleId()).orElseThrow();
        board.slide(move.vehicleId(), move.steps());
        LOG.info("Computer moved {} by {}", move.vehicleId(), move.steps());
        out.println("Computer moved " + describe(vehicle, move.steps()) + ".");
        return false;
    }

    private void finish(String winner, String loser) {
        out.println();
        out.println(winner + " wins!");
        LOG.info("Game finished, winner: {}", winner);
        try {
            scores.recordResult(winner, loser);
        } catch (ScoreStorageException e) {
            LOG.error("Cannot save the result", e);
            out.println("Could not save the result: " + e.getMessage());
        }
        printScores();
    }

    private void printScores() {
        try {
            List<ScoreEntry> table = scores.highScores();
            out.println("--- High scores ---");
            if (table.isEmpty()) {
                out.println("(no games recorded yet)");
            }
            int rank = 1;
            for (ScoreEntry entry : table) {
                out.printf("%2d. %-20s %d win(s)%n", rank++, entry.name(), entry.wins());
            }
        } catch (ScoreStorageException e) {
            LOG.error("Cannot read the high scores", e);
            out.println("High scores are unavailable: " + e.getMessage());
        }
    }

    private void printBoard() {
        out.println();
        out.print(level.board().render());
        Hero human = level.human();
        Hero cpu = level.computer();
        out.println("Your car: " + human.vehicleId() + " (exit: " + human.exit().name().toLowerCase(Locale.ROOT)
                + " edge) | Computer's car: " + cpu.vehicleId() + " (exit: "
                + cpu.exit().name().toLowerCase(Locale.ROOT) + " edge)");
    }

    private void printHelp() {
        out.println("Commands:");
        out.println("  <from> <to>      slide the vehicle on <from> so that this cell moves to <to>, e.g. b2 d2");
        out.println("  <cell> exit      drive your car off the board through its exit, e.g. d2 exit");
        out.println("  save <file>      write the board to a text file     load <file>     read it back");
        out.println("  savexml <file>   save the whole game as XML         loadxml <file>  restore it");
        out.println("  scores | help | quit");
    }
}
