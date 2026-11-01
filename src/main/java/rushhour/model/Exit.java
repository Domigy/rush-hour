package rushhour.model;

import java.util.Objects;

/**
 * Kijarat koordinata es irany VO.
 */
public final class Exit {

    private final Position position;
    private final Direction exitDirection;

    public Exit(Position position, Direction exitDirection) {
        this.position = Objects.requireNonNull(position, "A kijárat pozíciója nem lehet null.");
        this.exitDirection = Objects.requireNonNull(exitDirection, "A kijárat iránya nem lehet null.");
    }

    public Position getPosition() {
        return position;
    }

    public Direction getExitDirection() {
        return exitDirection;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Exit other)) {
            return false;
        }
        return position.equals(other.position) && exitDirection == other.exitDirection;
    }

    @Override
    public int hashCode() {
        return Objects.hash(position, exitDirection);
    }

    @Override
    public String toString() {
        return "Kijárat{pozíció=" + position + ", irány=" + exitDirection.getHungarianLabel() + '}';
    }
}
