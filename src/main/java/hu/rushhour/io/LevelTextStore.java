package hu.rushhour.io;

import hu.rushhour.logic.Board;
import hu.rushhour.logic.Level;
import hu.rushhour.model.Hero;
import hu.rushhour.model.Orientation;
import hu.rushhour.model.Position;
import hu.rushhour.model.Side;
import hu.rushhour.model.Vehicle;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Reads and writes boards as plain text files:
 * <pre>
 * SIZE 6 12
 * HUMAN A RIGHT
 * COMPUTER B LEFT
 * VEHICLE A H 2 b2
 * </pre>
 */
public class LevelTextStore {

    public Level read(Path path) throws IOException, LevelFormatException {
        return parse(Files.readAllLines(path, StandardCharsets.UTF_8));
    }

    public void write(Path path, Level level) throws IOException {
        Files.write(path, format(level), StandardCharsets.UTF_8);
    }

    public Level parse(List<String> lines) throws LevelFormatException {
        Board board = null;
        Hero human = null;
        Hero computer = null;
        int lineNo = 0;
        for (String raw : lines) {
            lineNo++;
            String line = raw.trim();
            if (line.isEmpty() || line.startsWith("#")) {
                continue;
            }
            String[] t = line.split("\\s+");
            try {
                switch (t[0].toUpperCase(Locale.ROOT)) {
                    case "SIZE" -> {
                        expect(t, 3);
                        board = new Board(Integer.parseInt(t[1]), Integer.parseInt(t[2]));
                    }
                    case "HUMAN" -> {
                        expect(t, 3);
                        human = new Hero(singleChar(t[1]), Side.valueOf(t[2].toUpperCase(Locale.ROOT)));
                    }
                    case "COMPUTER" -> {
                        expect(t, 3);
                        computer = new Hero(singleChar(t[1]), Side.valueOf(t[2].toUpperCase(Locale.ROOT)));
                    }
                    case "VEHICLE" -> {
                        expect(t, 5);
                        if (board == null) {
                            throw new IllegalArgumentException("SIZE must be defined first");
                        }
                        board.addVehicle(new Vehicle(singleChar(t[1]), parseOrientation(t[2]),
                                Integer.parseInt(t[3]), Position.parse(t[4])));
                    }
                    default -> throw new IllegalArgumentException("Unknown keyword '" + t[0] + "'");
                }
            } catch (IllegalArgumentException e) {
                throw new LevelFormatException("Line " + lineNo + ": " + e.getMessage(), e);
            }
        }
        if (board == null || human == null || computer == null) {
            throw new LevelFormatException("SIZE, HUMAN and COMPUTER lines are required");
        }
        try {
            return new Level(board, human, computer);
        } catch (IllegalArgumentException e) {
            throw new LevelFormatException(e.getMessage(), e);
        }
    }

    public List<String> format(Level level) {
        Board board = level.board();
        List<String> lines = new ArrayList<>();
        lines.add("# Rush Hour board");
        lines.add("SIZE " + board.getRows() + " " + board.getCols());
        lines.add("HUMAN " + level.human().vehicleId() + " " + level.human().exit());
        lines.add("COMPUTER " + level.computer().vehicleId() + " " + level.computer().exit());
        for (Vehicle v : board.getVehicles()) {
            String orientation = v.orientation() == Orientation.HORIZONTAL ? "H" : "V";
            lines.add("VEHICLE " + v.id() + " " + orientation + " " + v.length() + " " + v.origin());
        }
        return lines;
    }

    static char singleChar(String text) {
        if (text.length() != 1) {
            throw new IllegalArgumentException("Vehicle id must be a single character: '" + text + "'");
        }
        return text.charAt(0);
    }

    private static void expect(String[] tokens, int count) {
        if (tokens.length != count) {
            throw new IllegalArgumentException(tokens[0] + " needs " + (count - 1) + " values");
        }
    }

    private static Orientation parseOrientation(String text) {
        return switch (text.toUpperCase(Locale.ROOT)) {
            case "H" -> Orientation.HORIZONTAL;
            case "V" -> Orientation.VERTICAL;
            default -> throw new IllegalArgumentException("Orientation must be H or V");
        };
    }
}
