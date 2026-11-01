package rushhour.model;

/**
 * Jarmu tajolasa (vizszintes vagy fuggoleges).
 */
public enum Orientation {
    HORIZONTAL,
    VERTICAL;

    public boolean supports(Direction direction) {
        if (direction == null) {
            return false;
        }
        return this == HORIZONTAL ? direction.isHorizontal() : direction.isVertical();
    }
}
