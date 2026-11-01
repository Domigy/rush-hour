package rushhour.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Immutabilis jarmu VO.
 */
public final class Vehicle {

    private final String id;
    private final Orientation orientation;
    private final int length;
    private final Position topLeft;
    private final VehicleRole role;

    public Vehicle(String id, Orientation orientation, int length, Position topLeft, VehicleRole role) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("A jármű azonosítója nem lehet üres.");
        }
        if (length < 1) {
            throw new IllegalArgumentException("A jármű hosszának pozitívnak kell lennie: " + length);
        }
        this.id = id.trim().toUpperCase();
        this.orientation = Objects.requireNonNull(orientation, "A tájolás nem lehet null.");
        this.length = length;
        this.topLeft = Objects.requireNonNull(topLeft, "A bal-felső pozíció nem lehet null.");
        this.role = Objects.requireNonNull(role, "A jármű szerepköre nem lehet null.");
    }

    public String getId() {
        return id;
    }

    public Orientation getOrientation() {
        return orientation;
    }

    public int getLength() {
        return length;
    }

    public Position getTopLeft() {
        return topLeft;
    }

    public VehicleRole getRole() {
        return role;
    }

    public List<Position> occupiedPositions() {
        List<Position> positions = new ArrayList<>(length);
        for (int i = 0; i < length; i++) {
            int r = topLeft.getRow() + (orientation == Orientation.VERTICAL ? i : 0);
            int c = topLeft.getCol() + (orientation == Orientation.HORIZONTAL ? i : 0);
            positions.add(new Position(r, c));
        }
        return Collections.unmodifiableList(positions);
    }

    public boolean occupies(Position position) {
        return occupiedPositions().contains(position);
    }

    public Position leadingPosition(Direction direction) {
        if (!orientation.supports(direction)) {
            throw new IllegalArgumentException("A(z) " + id + " jármű nem mozgatható ebbe az irányba: " + direction);
        }
        if (direction == Direction.UP || direction == Direction.LEFT) {
            return topLeft;
        }
        int offset = length - 1;
        return new Position(
                topLeft.getRow() + (orientation == Orientation.VERTICAL ? offset : 0),
                topLeft.getCol() + (orientation == Orientation.HORIZONTAL ? offset : 0)
        );
    }

    public Vehicle moved(Direction direction, int steps) {
        if (!orientation.supports(direction)) {
            throw new IllegalArgumentException("A(z) " + id + " jármű nem mozgatható ebbe az irányba: " + direction);
        }
        return new Vehicle(id, orientation, length, topLeft.moved(direction, steps), role);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Vehicle other)) {
            return false;
        }
        return length == other.length
                && id.equals(other.id)
                && orientation == other.orientation
                && topLeft.equals(other.topLeft)
                && role == other.role;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, orientation, length, topLeft, role);
    }

    @Override
    public String toString() {
        return "Vehicle{id='" + id + "', orientation=" + orientation
                + ", length=" + length + ", topLeft=" + topLeft + ", role=" + role + '}';
    }
}
