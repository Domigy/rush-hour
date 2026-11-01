package rushhour.model;

import java.util.Objects;

/**
 * Jatekos nev + nyert meccsek szama VO.
 */
public final class PlayerScore {

    private final String playerName;
    private final int wins;

    public PlayerScore(String playerName, int wins) {
        if (playerName == null || playerName.isBlank()) {
            throw new IllegalArgumentException("A játékos neve nem lehet üres.");
        }
        if (wins < 0) {
            throw new IllegalArgumentException("A győzelmek száma nem lehet negatív: " + wins);
        }
        this.playerName = playerName.trim();
        this.wins = wins;
    }

    public String getPlayerName() {
        return playerName;
    }

    public int getWins() {
        return wins;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof PlayerScore other)) {
            return false;
        }
        return wins == other.wins && playerName.equals(other.playerName);
    }

    @Override
    public int hashCode() {
        return Objects.hash(playerName, wins);
    }

    @Override
    public String toString() {
        return playerName + ": " + wins + " győzelem";
    }
}
