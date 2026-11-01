package rushhour.model;

public enum GamePhase {
    PLAYING("JÁTÉKBAN"),
    GAME_ENDED("JÁTÉK VÉGE");

    private final String displayName;

    GamePhase(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
