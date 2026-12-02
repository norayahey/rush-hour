package hu.rushhour.logic;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import hu.rushhour.model.Move;
import hu.rushhour.model.Orientation;
import hu.rushhour.model.Position;
import hu.rushhour.model.Side;
import hu.rushhour.model.Vehicle;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class BoardTest {

    private Board board;

    private static Vehicle vehicle(char id, Orientation o, int length, String cell) {
        return new Vehicle(id, o, length, Position.parse(cell));
    }

    @BeforeEach
    void setUp() {
        board = new Board(6, 6);
        board.addVehicle(vehicle('A', Orientation.HORIZONTAL, 2, "b3"));
        board.addVehicle(vehicle('C', Orientation.VERTICAL, 3, "e2"));
    }

    @Test
    void rejectsInvalidSizes() {
        assertThrows(IllegalArgumentException.class, () -> new Board(1, 5));
        assertThrows(IllegalArgumentException.class, () -> new Board(5, 27));
    }

    @Test
    void rejectsBadVehicles() {
        assertThrows(IllegalArgumentException.class,
                () -> board.addVehicle(vehicle('D', Orientation.VERTICAL, 2, "c2")));
        assertThrows(IllegalArgumentException.class,
                () -> board.addVehicle(vehicle('E', Orientation.HORIZONTAL, 2, "f1")));
        assertThrows(IllegalArgumentException.class,
                () -> board.addVehicle(vehicle('A', Orientation.HORIZONTAL, 2, "a6")));
    }

    @Test
    void findsVehicles() {
        assertEquals('C', board.vehicleAt(Position.parse("e3")).orElseThrow().id());
        assertTrue(board.vehicleAt(Position.parse("a1")).isEmpty());
        assertTrue(board.getVehicle('Z').isEmpty());
        assertEquals(2, board.getVehicles().size());
        assertThrows(UnsupportedOperationException.class, () -> board.getVehicles().clear());
        assertEquals(6, board.getRows());
        assertEquals(6, board.getCols());
    }

    @Test
    void countsFreeSteps() {
        Vehicle a = board.getVehicle('A').orElseThrow();
        Vehicle c = board.getVehicle('C').orElseThrow();
        assertEquals(1, board.freeSteps(a, 1));
        assertEquals(1, board.freeSteps(a, -1));
        assertEquals(1, board.freeSteps(c, -1));
        assertEquals(2, board.freeSteps(c, 1));
        assertEquals(0, board.freeSteps(a, 0));
        assertEquals(2, board.distanceToEdge(c, 1));
        assertEquals(1, board.distanceToEdge(c, -1));
        assertEquals(3, board.distanceToEdge(a, 1));
        assertEquals(1, board.distanceToEdge(a, -1));
    }

    @Test
    void checksAndAppliesSlides() {
        assertTrue(board.canSlide('A', 1));
        assertTrue(board.canSlide('A', -1));
        assertFalse(board.canSlide('A', 2));
        assertFalse(board.canSlide('A', -2));
        assertFalse(board.canSlide('A', 0));
        assertFalse(board.canSlide('Z', 1));
        board.slide('A', 1);
        assertEquals(Position.parse("c3"), board.getVehicle('A').orElseThrow().origin());
        assertThrows(IllegalArgumentException.class, () -> board.slide('A', 1));
    }

    @Test
    void listsLegalSlides() {
        assertEquals(List.of(Move.slide('A', -1), Move.slide('A', 1)), board.legalSlides('A'));
        assertTrue(board.legalSlides('Z').isEmpty());
    }

    @Test
    void handlesExit() {
        Board small = new Board(3, 4);
        small.addVehicle(vehicle('A', Orientation.HORIZONTAL, 2, "b2"));
        assertTrue(small.canExit('A', Side.RIGHT));
        assertTrue(small.canExit('A', Side.LEFT));
        assertFalse(small.canExit('A', Side.TOP));
        assertFalse(small.canExit('Z', Side.RIGHT));
        assertFalse(board.canExit('A', Side.RIGHT));
        assertThrows(IllegalArgumentException.class, () -> board.exit('A', Side.RIGHT));
        small.exit('A', Side.RIGHT);
        assertTrue(small.getVehicle('A').isEmpty());
    }

    @Test
    void rendersBoard() {
        Board small = new Board(2, 3);
        small.addVehicle(vehicle('A', Orientation.HORIZONTAL, 2, "a1"));
        small.addVehicle(vehicle('B', Orientation.VERTICAL, 2, "c1"));
        assertEquals("    a b c \n 1  A A B \n 2  . . B \n", small.render());
    }
}
