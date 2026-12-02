package hu.rushhour.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class ModelTest {

    @Test
    void positionParsesCoordinates() {
        assertEquals(new Position(2, 1), Position.parse("b3"));
        assertEquals(new Position(9, 11), Position.parse("L10"));
        assertEquals("b3", Position.parse("b3").toString());
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "3b", "b", "b0", "bx", "#1"})
    void positionRejectsInvalidText(String text) {
        assertThrows(IllegalArgumentException.class, () -> Position.parse(text));
    }

    @Test
    void positionRejectsNull() {
        assertThrows(IllegalArgumentException.class, () -> Position.parse(null));
    }

    @Test
    void vehicleCellsAndMovement() {
        Vehicle v = new Vehicle('A', Orientation.HORIZONTAL, 3, Position.parse("b2"));
        assertEquals(List.of(Position.parse("b2"), Position.parse("c2"), Position.parse("d2")), v.cells());
        assertEquals(Position.parse("d2"), v.last());
        assertEquals(Position.parse("c2"), v.moved(1).origin());
        assertEquals(Position.parse("b2"), v.origin());
    }

    @Test
    void vehicleValidatesArguments() {
        Position p = Position.parse("a1");
        assertThrows(IllegalArgumentException.class, () -> new Vehicle(' ', Orientation.VERTICAL, 2, p));
        assertThrows(IllegalArgumentException.class, () -> new Vehicle('A', Orientation.VERTICAL, 1, p));
    }

    @Test
    void moveFactoriesValidate() {
        assertEquals(new Move('A', 2, false), Move.slide('A', 2));
        assertEquals(new Move('A', 0, true), Move.exit('A'));
        assertThrows(IllegalArgumentException.class, () -> Move.slide('A', 0));
        assertThrows(IllegalArgumentException.class, () -> new Move('A', 1, true));
    }
}
