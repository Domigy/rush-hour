package rushhour.model;

public enum PlayerType {
    HUMAN("Játékos"),
    AI("Gép (AI)");

    private final String displayName;

    PlayerType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public PlayerType opponent() {
        return this == HUMAN ? AI : HUMAN;
    }
}
