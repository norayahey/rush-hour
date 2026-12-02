package hu.rushhour.model;

/** An edge of the board through which a target vehicle can leave. */
public enum Side {
    LEFT(Orientation.HORIZONTAL, -1),
    RIGHT(Orientation.HORIZONTAL, 1),
    TOP(Orientation.VERTICAL, -1),
    BOTTOM(Orientation.VERTICAL, 1);

    private final Orientation orientation;
    private final int direction;

    Side(Orientation orientation, int direction) {
        this.orientation = orientation;
        this.direction = direction;
    }

    /** Orientation a vehicle needs in order to leave through this edge. */
    public Orientation getOrientation() {
        return orientation;
    }

    /** -1 (towards smaller coordinates) or +1 (towards bigger coordinates). */
    public int getDirection() {
        return direction;
    }
}
