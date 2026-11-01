package rushhour.model;

/**
 * Mozgasi iranyok a tablan.
 */
public enum Direction {
    UP(-1, 0, "FEL"),
    DOWN(1, 0, "LE"),
    LEFT(0, -1, "BALRA"),
    RIGHT(0, 1, "JOBBRA");

    private final int rowStep;
    private final int colStep;
    private final String hungarianLabel;

    Direction(int rowStep, int colStep, String hungarianLabel) {
        this.rowStep = rowStep;
        this.colStep = colStep;
        this.hungarianLabel = hungarianLabel;
    }

    public int getRowStep() {
        return rowStep;
    }

    public int getColStep() {
        return colStep;
    }

    public String getHungarianLabel() {
        return hungarianLabel;
    }

    public boolean isHorizontal() {
        return this == LEFT || this == RIGHT;
    }

    public boolean isVertical() {
        return this == UP || this == DOWN;
    }

    /**
     * Szovegbol iranyt csinal (magyar es angol roviditesekkel).
     */
    public static Direction fromToken(String token) {
        if (token == null || token.isBlank()) {
            throw new IllegalArgumentException("Az irány megadása nem lehet üres.");
        }
        return switch (token.trim().toUpperCase()) {
            case "UP", "U", "FEL", "F", "N" -> UP;
            case "DOWN", "D", "LE", "S" -> DOWN;
            case "LEFT", "L", "BAL", "BALRA", "B", "W" -> LEFT;
            case "RIGHT", "R", "JOBB", "JOBBRA", "J", "E" -> RIGHT;
            default -> throw new IllegalArgumentException("Ismeretlen irány: " + token);
        };
    }
}
