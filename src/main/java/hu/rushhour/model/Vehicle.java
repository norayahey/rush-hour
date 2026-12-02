package hu.rushhour.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Immutable vehicle (value object): a 1-dimensional piece of fixed orientation and length.
 * {@code origin} is the top-most / left-most cell. Moving a vehicle returns a new instance.
 */
public record Vehicle(char id, Orientation orientation, int length, Position origin) {

    public Vehicle {
        if (!Character.isLetterOrDigit(id)) {
            throw new IllegalArgumentException("Vehicle id must be a letter or a digit");
        }
        Objects.requireNonNull(orientation, "orientation");
        Objects.requireNonNull(origin, "origin");
        if (length < 2) {
            throw new IllegalArgumentException("Vehicle length must be at least 2");
        }
    }

    /** All cells covered by this vehicle (unmodifiable). */
    public List<Position> cells() {
        List<Position> cells = new ArrayList<>();
        for (int i = 0; i < length; i++) {
            cells.add(origin.shift(orientation, i));
        }
        return List.copyOf(cells);
    }

    /** The bottom-most / right-most cell. */
    public Position last() {
        return origin.shift(orientation, length - 1);
    }

    public boolean occupies(Position position) {
        return cells().contains(position);
    }

    /** A copy of this vehicle slid by {@code steps} cells (negative = left/up). */
    public Vehicle moved(int steps) {
        return new Vehicle(id, orientation, length, origin.shift(orientation, steps));
    }

    @Override
    public String toString() {
        return id + "(" + orientation + ", length " + length + ", at " + origin + ")";
    }
}
