package rushhour.model;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Immutabilis jatektabla allapot.
 */
public final class Board {

    private final int rows;
    private final int cols;
    private final List<Vehicle> vehicles;
    private final Exit humanExit;
    private final Exit aiExit;
    private final PlayerType currentPlayer;
    private final PlayerType winner;

    public Board(int rows, int cols, List<Vehicle> vehicles,
                 Exit humanExit, Exit aiExit, PlayerType currentPlayer) {
        this(rows, cols, vehicles, humanExit, aiExit, currentPlayer, null);
    }

    public Board(int rows, int cols, List<Vehicle> vehicles,
                 Exit humanExit, Exit aiExit, PlayerType currentPlayer, PlayerType winner) {
        if (rows <= 0 || cols <= 0) {
            throw new IllegalArgumentException("A tábla méreteinek pozitívnak kell lenniük: " + rows + "x" + cols);
        }
        Objects.requireNonNull(vehicles, "A járműlista nem lehet null.");
        this.rows = rows;
        this.cols = cols;
        // Id szerint rendezzuk, igy fajlbol visszatoltve is mindig egyezik az equals()
        this.vehicles = Collections.unmodifiableList(
                vehicles.stream().sorted(Comparator.comparing(Vehicle::getId)).toList());
        this.humanExit = humanExit;
        this.aiExit = aiExit;
        this.currentPlayer = Objects.requireNonNull(currentPlayer, "A soron lévő játékos nem lehet null.");
        this.winner = winner;
    }

    public int getRows() {
        return rows;
    }

    public int getCols() {
        return cols;
    }

    public List<Vehicle> getVehicles() {
        return vehicles;
    }

    public Exit getHumanExit() {
        return humanExit;
    }

    public Exit getAiExit() {
        return aiExit;
    }

    public PlayerType getCurrentPlayer() {
        return currentPlayer;
    }

    public PlayerType getWinner() {
        return winner;
    }

    public boolean isGameOver() {
        return winner != null;
    }

    public Optional<Vehicle> findVehicle(String id) {
        if (id == null) {
            return Optional.empty();
        }
        String normalized = id.trim().toUpperCase();
        return vehicles.stream()
                .filter(v -> v.getId().equals(normalized))
                .findFirst();
    }

    public Exit exitForRole(VehicleRole role) {
        if (role == VehicleRole.HERO_HUMAN) {
            return humanExit;
        }
        if (role == VehicleRole.HERO_AI) {
            return aiExit;
        }
        return null;
    }

    public Board withUpdatedState(List<Vehicle> updatedVehicles, PlayerType nextPlayer, PlayerType gameWinner) {
        return new Board(rows, cols, updatedVehicles, humanExit, aiExit, nextPlayer, gameWinner);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Board other)) {
            return false;
        }
        return rows == other.rows
                && cols == other.cols
                && vehicles.equals(other.vehicles)
                && Objects.equals(humanExit, other.humanExit)
                && Objects.equals(aiExit, other.aiExit)
                && currentPlayer == other.currentPlayer
                && winner == other.winner;
    }

    @Override
    public int hashCode() {
        return Objects.hash(rows, cols, vehicles, humanExit, aiExit, currentPlayer, winner);
    }

    @Override
    public String toString() {
        return "Board{" + rows + "x" + cols
                + ", járművek=" + vehicles.size()
                + ", soron=" + currentPlayer
                + ", győztes=" + winner + '}';
    }
}
