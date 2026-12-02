package hu.rushhour.logic;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import hu.rushhour.model.Hero;
import hu.rushhour.model.Move;
import hu.rushhour.model.Orientation;
import hu.rushhour.model.Position;
import hu.rushhour.model.Side;
import hu.rushhour.model.Vehicle;
import java.util.Optional;
import java.util.Random;
import org.junit.jupiter.api.Test;

class LevelAndComputerTest {

    private static Vehicle vehicle(char id, Orientation o, int length, String cell) {
        return new Vehicle(id, o, length, Position.parse(cell));
    }

    @Test
    void defaultLevelIsValidAndFresh() {
        Level first = DefaultLevel.create();
        assertEquals(6, first.board().getRows());
        assertEquals(12, first.board().getCols());
        assertEquals('A', first.human().vehicleId());
        assertEquals(Side.LEFT, first.computer().exit());
        assertNotSame(first.board(), DefaultLevel.create().board());
    }

    @Test
    void levelValidatesHeroes() {
        Board board = new Board(3, 3);
        board.addVehicle(vehicle('A', Orientation.HORIZONTAL, 2, "a1"));
        board.addVehicle(vehicle('B', Orientation.HORIZONTAL, 2, "a2"));
        assertThrows(IllegalArgumentException.class,
                () -> new Level(board, new Hero('A', Side.RIGHT), new Hero('A', Side.LEFT)));
        assertThrows(IllegalArgumentException.class,
                () -> new Level(board, new Hero('A', Side.RIGHT), new Hero('Z', Side.LEFT)));
        assertThrows(IllegalArgumentException.class,
                () -> new Level(board, new Hero('A', Side.TOP), new Hero('B', Side.LEFT)));
    }

    @Test
    void computerAlwaysPicksLegalMoves() {
        for (int seed = 0; seed < 100; seed++) {
            Level level = DefaultLevel.create();
            Board board = level.board();
            Move move = new ComputerPlayer(new Random(seed)).chooseMove(board, level.computer()).orElseThrow();
            if (move.exit()) {
                assertTrue(board.canExit(move.vehicleId(), level.computer().exit()));
            } else {
                assertTrue(board.canSlide(move.vehicleId(), move.steps()));
            }
        }
    }

    @Test
    void computerReturnsEmptyWhenNothingMoves() {
        Board board = new Board(2, 3);
        board.addVehicle(vehicle('A', Orientation.HORIZONTAL, 2, "a1"));
        board.addVehicle(vehicle('B', Orientation.HORIZONTAL, 2, "a2"));
        board.addVehicle(vehicle('C', Orientation.VERTICAL, 2, "c1"));
        Optional<Move> move = new ComputerPlayer(new Random(1)).chooseMove(board, new Hero('A', Side.RIGHT));
        assertTrue(move.isEmpty());
    }

    @Test
    void computerCanChooseExit() {
        Board board = new Board(2, 3);
        board.addVehicle(vehicle('C', Orientation.VERTICAL, 2, "a1"));
        board.addVehicle(vehicle('A', Orientation.HORIZONTAL, 2, "b1"));
        board.addVehicle(vehicle('B', Orientation.HORIZONTAL, 2, "b2"));
        Optional<Move> move = new ComputerPlayer(new Random(1)).chooseMove(board, new Hero('A', Side.RIGHT));
        assertEquals(Optional.of(Move.exit('A')), move);
    }
}
