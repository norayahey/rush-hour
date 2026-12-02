package hu.rushhour.logic;

import hu.rushhour.model.Move;
import hu.rushhour.model.Orientation;
import hu.rushhour.model.Position;
import hu.rushhour.model.Side;
import hu.rushhour.model.Vehicle;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** The N x M board: knows the vehicles on it and applies the sliding rules. */
public class Board {

    private final int rows;
    private final int cols;
    private final Map<Character, Vehicle> vehicles = new LinkedHashMap<>();

    public Board(int rows, int cols) {
        if (rows < 2 || cols < 2 || cols > 26) {
            throw new IllegalArgumentException("Board must have at least 2 rows, and 2 to 26 columns");
        }
        this.rows = rows;
        this.cols = cols;
    }

    public int getRows() {
        return rows;
    }

    public int getCols() {
        return cols;
    }

    public boolean inBounds(Position p) {
        return p.row() >= 0 && p.row() < rows && p.col() >= 0 && p.col() < cols;
    }

    public void addVehicle(Vehicle vehicle) {
        if (vehicles.containsKey(vehicle.id())) {
            throw new IllegalArgumentException("Duplicate vehicle id " + vehicle.id());
        }
        for (Position p : vehicle.cells()) {
            if (!inBounds(p)) {
                throw new IllegalArgumentException("Vehicle " + vehicle.id() + " leaves the board");
            }
            if (vehicleAt(p).isPresent()) {
                throw new IllegalArgumentException("Vehicle " + vehicle.id() + " overlaps another vehicle at " + p);
            }
        }
        vehicles.put(vehicle.id(), vehicle);
    }

    public Optional<Vehicle> vehicleAt(Position p) {
        return vehicles.values().stream().filter(v -> v.occupies(p)).findFirst();
    }

    public Optional<Vehicle> getVehicle(char id) {
        return Optional.ofNullable(vehicles.get(id));
    }

    public List<Vehicle> getVehicles() {
        return List.copyOf(vehicles.values());
    }

    /** Number of free cells in front of the vehicle in the given direction (sign of {@code direction}). */
    public int freeSteps(Vehicle vehicle, int direction) {
        int step = Integer.signum(direction);
        if (step == 0) {
            return 0;
        }
        Position front = step > 0 ? vehicle.last() : vehicle.origin();
        Position next = front.shift(vehicle.orientation(), step);
        int count = 0;
        while (inBounds(next) && vehicleAt(next).isEmpty()) {
            count++;
            next = next.shift(vehicle.orientation(), step);
        }
        return count;
    }

    /** Number of cells between the vehicle and the board edge in the given direction. */
    public int distanceToEdge(Vehicle vehicle, int direction) {
        boolean horizontal = vehicle.orientation() == Orientation.HORIZONTAL;
        if (direction > 0) {
            Position last = vehicle.last();
            return horizontal ? cols - 1 - last.col() : rows - 1 - last.row();
        }
        Position first = vehicle.origin();
        return horizontal ? first.col() : first.row();
    }

    public boolean canSlide(char id, int steps) {
        Vehicle vehicle = vehicles.get(id);
        if (vehicle == null || steps == 0) {
            return false;
        }
        return Math.abs(steps) <= freeSteps(vehicle, steps);
    }

    public void slide(char id, int steps) {
        if (!canSlide(id, steps)) {
            throw new IllegalArgumentException("Illegal move: " + id + " by " + steps);
        }
        vehicles.put(id, vehicles.get(id).moved(steps));
    }

    /** All legal slides of one vehicle (every distance in both directions). */
    public List<Move> legalSlides(char id) {
        List<Move> moves = new ArrayList<>();
        Vehicle vehicle = vehicles.get(id);
        if (vehicle == null) {
            return moves;
        }
        int back = freeSteps(vehicle, -1);
        int forward = freeSteps(vehicle, 1);
        for (int s = 1; s <= back; s++) {
            moves.add(Move.slide(id, -s));
        }
        for (int s = 1; s <= forward; s++) {
            moves.add(Move.slide(id, s));
        }
        return moves;
    }

    /** True if the vehicle has a completely free path to the given edge. */
    public boolean canExit(char id, Side side) {
        Vehicle vehicle = vehicles.get(id);
        if (vehicle == null || vehicle.orientation() != side.getOrientation()) {
            return false;
        }
        int direction = side.getDirection();
        return freeSteps(vehicle, direction) == distanceToEdge(vehicle, direction);
    }

    /** Drives the vehicle off the board through the given edge. */
    public void exit(char id, Side side) {
        if (!canExit(id, side)) {
            throw new IllegalArgumentException("Vehicle " + id + " cannot leave through the " + side + " edge");
        }
        vehicles.remove(id);
    }

    /** Text drawing of the board with column letters and row numbers. */
    public String render() {
        char[][] grid = new char[rows][cols];
        for (char[] row : grid) {
            Arrays.fill(row, '.');
        }
        for (Vehicle v : vehicles.values()) {
            for (Position p : v.cells()) {
                grid[p.row()][p.col()] = v.id();
            }
        }
        StringBuilder sb = new StringBuilder("    ");
        for (int c = 0; c < cols; c++) {
            sb.append((char) ('a' + c)).append(' ');
        }
        sb.append('\n');
        for (int r = 0; r < rows; r++) {
            sb.append(String.format("%2d  ", r + 1));
            for (int c = 0; c < cols; c++) {
                sb.append(grid[r][c]).append(' ');
            }
            sb.append('\n');
        }
        return sb.toString();
    }
}
