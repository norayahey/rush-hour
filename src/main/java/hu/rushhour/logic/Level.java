package hu.rushhour.logic;

import hu.rushhour.model.Hero;
import hu.rushhour.model.Vehicle;
import java.util.Objects;

/**
 * A starting position: the board plus the two players' target vehicles.
 */
public record Level(Board board, Hero human, Hero computer) {

    public Level(Board board, Hero human, Hero computer) {
        this.board = Objects.requireNonNull(board, "board");
        this.human = Objects.requireNonNull(human, "human");
        this.computer = Objects.requireNonNull(computer, "computer");
        if (human.vehicleId() == computer.vehicleId()) {
            throw new IllegalArgumentException("The two players need different target vehicles");
        }
        check(human);
        check(computer);
    }

    private void check(Hero hero) {
        Vehicle vehicle = board.getVehicle(hero.vehicleId()).orElseThrow(
                () -> new IllegalArgumentException("Target vehicle " + hero.vehicleId() + " is not on the board"));
        if (vehicle.orientation() != hero.exit().getOrientation()) {
            throw new IllegalArgumentException(
                    "Vehicle " + hero.vehicleId() + " cannot leave through the " + hero.exit() + " edge");
        }
    }
}
