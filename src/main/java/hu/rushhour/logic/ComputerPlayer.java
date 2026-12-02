package hu.rushhour.logic;

import hu.rushhour.model.Hero;
import hu.rushhour.model.Move;
import hu.rushhour.model.Vehicle;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Random;

/**
 * The (very simple) computer opponent: picks a random vehicle and a random legal move of it;
 * if the vehicle has no legal move it picks another one, until a movable vehicle is found.
 */
public class ComputerPlayer {

    private final Random random;

    public ComputerPlayer(Random random) {
        this.random = random;
    }

    /** Returns a random legal move, or empty if no vehicle can move at all. */
    public Optional<Move> chooseMove(Board board, Hero own) {
        List<Vehicle> candidates = new ArrayList<>(board.getVehicles());
        while (!candidates.isEmpty()) {
            Vehicle vehicle = candidates.remove(random.nextInt(candidates.size()));
            List<Move> moves = new ArrayList<>(board.legalSlides(vehicle.id()));
            if (vehicle.id() == own.vehicleId() && board.canExit(vehicle.id(), own.exit())) {
                moves.add(Move.exit(vehicle.id()));
            }
            if (!moves.isEmpty()) {
                return Optional.of(moves.get(random.nextInt(moves.size())));
            }
        }
        return Optional.empty();
    }
}
