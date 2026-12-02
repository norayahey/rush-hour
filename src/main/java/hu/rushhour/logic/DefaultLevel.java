package hu.rushhour.logic;

import hu.rushhour.model.Hero;
import hu.rushhour.model.Orientation;
import hu.rushhour.model.Position;
import hu.rushhour.model.Side;
import hu.rushhour.model.Vehicle;

/** The built-in 6 x 12 board used when no valid input file is available. */
public final class DefaultLevel {

    private DefaultLevel() {
    }

    public static Level create() {
        Board board = new Board(6, 12);
        add(board, 'A', Orientation.HORIZONTAL, 2, "b2");
        add(board, 'B', Orientation.HORIZONTAL, 2, "k5");
        add(board, 'C', Orientation.VERTICAL, 3, "e1");
        add(board, 'D', Orientation.VERTICAL, 2, "h2");
        add(board, 'E', Orientation.VERTICAL, 3, "g4");
        add(board, 'F', Orientation.VERTICAL, 2, "d5");
        add(board, 'G', Orientation.HORIZONTAL, 2, "i1");
        add(board, 'H', Orientation.VERTICAL, 2, "j3");
        return new Level(board, new Hero('A', Side.RIGHT), new Hero('B', Side.LEFT));
    }

    private static void add(Board board, char id, Orientation orientation, int length, String cell) {
        board.addVehicle(new Vehicle(id, orientation, length, Position.parse(cell)));
    }
}
