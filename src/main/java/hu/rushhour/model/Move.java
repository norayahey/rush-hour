package hu.rushhour.model;

/**
 * Immutable move (value object): either a slide by a signed number of steps (negative = left/up)
 * or driving the vehicle off the board through the owner's exit.
 */
public record Move(char vehicleId, int steps, boolean exit) {

    public Move {
        if (exit && steps != 0) {
            throw new IllegalArgumentException("An exit move has no steps");
        }
        if (!exit && steps == 0) {
            throw new IllegalArgumentException("A slide needs at least one step");
        }
    }

    public static Move slide(char vehicleId, int steps) {
        return new Move(vehicleId, steps, false);
    }

    public static Move exit(char vehicleId) {
        return new Move(vehicleId, 0, true);
    }

    @Override
    public String toString() {
        return exit ? vehicleId + " exits" : vehicleId + " slides " + steps;
    }
}
