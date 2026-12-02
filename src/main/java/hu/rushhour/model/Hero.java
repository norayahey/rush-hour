package hu.rushhour.model;

import java.util.Objects;

/** Immutable description of a player's target vehicle ("Hero Car") and the edge it has to leave through. */
public record Hero(char vehicleId, Side exit) {

    public Hero {
        Objects.requireNonNull(exit, "exit");
    }

    @Override
    public String toString() {
        return vehicleId + " -> " + exit;
    }
}
