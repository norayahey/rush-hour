package hu.rushhour.game;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import hu.rushhour.logic.Board;
import hu.rushhour.logic.ComputerPlayer;
import hu.rushhour.logic.Level;
import hu.rushhour.model.Hero;
import hu.rushhour.model.Move;
import hu.rushhour.model.Orientation;
import hu.rushhour.model.Position;
import hu.rushhour.model.Side;
import hu.rushhour.model.Vehicle;
import hu.rushhour.persistence.ScoreRepository;
import hu.rushhour.persistence.ScoreStorageException;
import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class GameTest {

    private final ScoreRepository scores = mock(ScoreRepository.class);
    private final ComputerPlayer computer = mock(ComputerPlayer.class);

    @TempDir
    Path tmp;

    private static Level smallLevel() {
        Board board = new Board(2, 4);
        board.addVehicle(new Vehicle('A', Orientation.HORIZONTAL, 2, Position.parse("a1")));
        board.addVehicle(new Vehicle('B', Orientation.HORIZONTAL, 2, Position.parse("a2")));
        return new Level(board, new Hero('A', Side.RIGHT), new Hero('B', Side.LEFT));
    }

    private String play(String input) {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(buffer, true, StandardCharsets.UTF_8);
        new Game(new BufferedReader(new StringReader(input)), out, smallLevel(), computer, scores).start();
        return buffer.toString(StandardCharsets.UTF_8);
    }

    @Test
    void humanWins() {
        String output = play("Tom\na1 c1\nc1 exit\n");
        assertTrue(output.contains("Tom wins!"));
        assertTrue(output.contains("Computer has no legal move and passes."));
        verify(scores).recordResult("Tom", "Computer");
    }

    @Test
    void computerWins() {
        when(computer.chooseMove(any(Board.class), any(Hero.class))).thenReturn(Optional.of(Move.exit('B')));
        String output = play("Tom\na1 c1\n");
        assertTrue(output.contains("Computer wins!"));
        verify(scores).recordResult("Computer", "Tom");
    }

    @Test
    void computerSlidesAHumanQuits() {
        when(computer.chooseMove(any(Board.class), any(Hero.class))).thenReturn(Optional.of(Move.slide('B', 1)));
        String output = play("Tom\na1 c1\nquit\n");
        assertTrue(output.contains("Computer moved B 1 step(s) right."));
        assertTrue(output.contains("Game aborted"));
        verify(scores, never()).recordResult(anyString(), anyString());
    }

    @Test
    void invalidInputIsExplained() {
        String output = play("Tom\n\nxyz\n1a 2b\nz9 a1\nb2 b1\nb2 b2\na2 exit\na1 zz\nhelp\nscores\nquit\n");
        assertTrue(output.contains("Unknown command"));
        assertTrue(output.contains("Invalid coordinate: 1a"));
        assertTrue(output.contains("no vehicle on z9"));
        assertTrue(output.contains("can only move horizontally"));
        assertTrue(output.contains("Illegal move"));
        assertTrue(output.contains("Only your own car"));
        assertTrue(output.contains("Invalid coordinate: zz"));
        assertTrue(output.contains("(no games recorded yet)"));
        verify(scores, never()).recordResult(anyString(), anyString());
    }

    @Test
    void blockedExitIsRejected() {
        Board board = new Board(3, 4);
        board.addVehicle(new Vehicle('A', Orientation.HORIZONTAL, 2, Position.parse("a1")));
        board.addVehicle(new Vehicle('B', Orientation.HORIZONTAL, 2, Position.parse("a3")));
        board.addVehicle(new Vehicle('C', Orientation.VERTICAL, 2, Position.parse("d1")));
        Level level = new Level(board, new Hero('A', Side.RIGHT), new Hero('B', Side.LEFT));
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(buffer, true, StandardCharsets.UTF_8);
        new Game(new BufferedReader(new StringReader("Tom\na1 exit\nquit\n")), out, level, computer, scores).start();
        assertTrue(buffer.toString(StandardCharsets.UTF_8).contains("The way to the exit is not clear."));
    }

    @Test
    void endOfInputQuitsAndBlankNameGetsDefault() {
        String output = play("\n");
        assertTrue(output.contains("Player> "));
        assertTrue(output.contains("Game aborted"));
    }

    @Test
    void fileCommandsWork() {
        String board = tmp.resolve("b.txt").toString();
        String xml = tmp.resolve("g.xml").toString();
        String output = play("Tom\nsave " + board + "\nload " + board + "\nsavexml " + xml
                + "\nloadxml " + xml + "\nsave\nload " + tmp.resolve("missing.txt") + "\nquit\n");
        assertTrue(Files.exists(tmp.resolve("b.txt")));
        assertTrue(Files.exists(tmp.resolve("g.xml")));
        assertTrue(output.contains("Board saved"));
        assertTrue(output.contains("Board loaded."));
        assertTrue(output.contains("Game saved"));
        assertTrue(output.contains("Game loaded."));
        assertTrue(output.contains("Usage: save"));
        assertTrue(output.contains("File error"));
    }

    @Test
    void databaseProblemsDoNotCrashTheGame() {
        doThrow(new ScoreStorageException("db down")).when(scores).recordResult(anyString(), anyString());
        when(scores.highScores()).thenThrow(new ScoreStorageException("db down"));
        String output = play("Tom\na1 c1\nc1 exit\n");
        assertTrue(output.contains("Could not save the result"));
        assertTrue(output.contains("High scores are unavailable"));
    }
}
