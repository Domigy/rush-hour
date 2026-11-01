package rushhour.model;

import java.util.Objects;

/**
 * Egy csusztatasi lepes adatai (VO).
 */
public final class Move {

    private final String vehicleId;
    private final Direction direction;
    private final int steps;
    private final boolean exitMove;

    public Move(String vehicleId, Direction direction, int steps) {
        this(vehicleId, direction, steps, false);
    }

    public Move(String vehicleId, Direction direction, int steps, boolean exitMove) {
        if (vehicleId == null || vehicleId.isBlank()) {
            throw new IllegalArgumentException("A jármű azonosítója nem lehet üres.");
        }
        if (steps < 1) {
            throw new IllegalArgumentException("A lépésszámnak legalább 1-nek kell lennie: " + steps);
        }
        this.vehicleId = vehicleId.trim().toUpperCase();
        this.direction = Objects.requireNonNull(direction, "Az irány nem lehet null.");
        this.steps = steps;
        this.exitMove = exitMove;
    }

    public String getVehicleId() {
        return vehicleId;
    }

    public Direction getDirection() {
        return direction;
    }

    public int getSteps() {
        return steps;
    }

    public boolean isExitMove() {
        return exitMove;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Move other)) {
            return false;
        }
        return steps == other.steps
                && exitMove == other.exitMove
                && vehicleId.equals(other.vehicleId)
                && direction == other.direction;
    }

    @Override
    public int hashCode() {
        return Objects.hash(vehicleId, direction, steps, exitMove);
    }

    @Override
    public String toString() {
        return vehicleId + " " + direction.getHungarianLabel() + " " + steps
                + (exitMove ? " (KIJÁRAT)" : "");
    }
}
