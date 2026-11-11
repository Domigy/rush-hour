package rushhour.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import rushhour.model.Board;
import rushhour.model.Direction;
import rushhour.model.Exit;
import rushhour.model.Move;
import rushhour.model.Orientation;
import rushhour.model.PlayerType;
import rushhour.model.Position;
import rushhour.model.Vehicle;
import rushhour.model.VehicleRole;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Random;
import java.util.Set;

/**
 * A jatekszabalyok, lepesellenorzes, gyozelmi feltetel es AI lepesek kezelese.
 */
public class BoardService {

    private static final Logger LOGGER = LoggerFactory.getLogger(BoardService.class);

    private Board board;
    private final Random random;

    public BoardService(Board board) {
        this(board, new Random());
    }

    public BoardService(Board board, Random random) {
        Objects.requireNonNull(board, "A tábla nem lehet null.");
        Objects.requireNonNull(random, "A véletlenszám-generátor nem lehet null.");
        validateBoard(board);
        this.board = board;
        this.random = random;
    }

    public Board getBoard() {
        return board;
    }

    /**
     * Ellenorzi, hogy nincs-e atfedes, duplikalt id vagy palyan kivuli jarmu/kijarat.
     */
    public static void validateBoard(Board candidate) {
        Set<String> seenIds = new HashSet<>();
        Set<Position> occupied = new HashSet<>();

        for (Vehicle v : candidate.getVehicles()) {
            if (!seenIds.add(v.getId())) {
                throw new IllegalArgumentException("Duplikált járműazonosító: " + v.getId());
            }
            for (Position pos : v.occupiedPositions()) {
                if (!isInside(candidate, pos)) {
                    throw new IllegalArgumentException(
                            "A(z) " + v.getId() + " jármű kilóg a tábláról itt: " + pos);
                }
                if (!occupied.add(pos)) {
                    throw new IllegalArgumentException(
                            "Átfedő járművek ezen a mezőn: " + pos + " (jármű: " + v.getId() + ")");
                }
            }
        }
        validateExit(candidate, candidate.getHumanExit(), "Játékos");
        validateExit(candidate, candidate.getAiExit(), "Gép (AI)");
    }

    private static void validateExit(Board board, Exit exit, String label) {
        if (exit == null) {
            return;
        }
        Position pos = exit.getPosition();
        if (!isInside(board, pos)) {
            throw new IllegalArgumentException(label + " kijárat a táblán kívülre esik: " + pos);
        }
        boolean validBorder = switch (exit.getExitDirection()) {
            case UP -> pos.getRow() == 0;
            case DOWN -> pos.getRow() == board.getRows() - 1;
            case LEFT -> pos.getCol() == 0;
            case RIGHT -> pos.getCol() == board.getCols() - 1;
        };
        if (!validBorder) {
            throw new IllegalArgumentException(
                    label + " kijárata (" + pos + ") nem a tábla "
                            + exit.getExitDirection().getHungarianLabel() + " szélén található.");
        }
    }

    /**
     * Alapertelmezett 6x12-es kezdo palya.
     */
    public static Board createDefaultBoard() {
        List<Vehicle> vehicles = List.of(
                new Vehicle("A", Orientation.HORIZONTAL, 2, new Position(2, 1), VehicleRole.HERO_HUMAN),
                new Vehicle("B", Orientation.HORIZONTAL, 2, new Position(3, 9), VehicleRole.HERO_AI),
                new Vehicle("C", Orientation.VERTICAL, 3, new Position(0, 3), VehicleRole.OBSTACLE),
                new Vehicle("D", Orientation.HORIZONTAL, 2, new Position(0, 4), VehicleRole.OBSTACLE),
                new Vehicle("E", Orientation.VERTICAL, 2, new Position(1, 6), VehicleRole.OBSTACLE),
                new Vehicle("F", Orientation.VERTICAL, 3, new Position(2, 8), VehicleRole.OBSTACLE),
                new Vehicle("G", Orientation.HORIZONTAL, 3, new Position(5, 2), VehicleRole.OBSTACLE),
                new Vehicle("H", Orientation.VERTICAL, 2, new Position(3, 2), VehicleRole.OBSTACLE),
                new Vehicle("I", Orientation.VERTICAL, 2, new Position(1, 10), VehicleRole.OBSTACLE),
                new Vehicle("J", Orientation.HORIZONTAL, 2, new Position(4, 4), VehicleRole.OBSTACLE),
                new Vehicle("K", Orientation.VERTICAL, 2, new Position(0, 7), VehicleRole.OBSTACLE),
                new Vehicle("L", Orientation.HORIZONTAL, 2, new Position(5, 8), VehicleRole.OBSTACLE)
        );
        Exit humanExit = new Exit(new Position(2, 11), Direction.RIGHT);
        Exit aiExit = new Exit(new Position(3, 0), Direction.LEFT);
        return new Board(6, 12, vehicles, humanExit, aiExit, PlayerType.HUMAN);
    }

    public static Board createEmptyBoard(int rows, int cols) {
        Exit humanExit = new Exit(new Position(Math.max(0, rows / 2 - 1), cols - 1), Direction.RIGHT);
        Exit aiExit = new Exit(new Position(Math.min(rows - 1, rows / 2), 0), Direction.LEFT);
        return new Board(rows, cols, List.of(), humanExit, aiExit, PlayerType.HUMAN);
    }

    public List<Move> determinePossibleMoves(String vehicleId) {
        if (board.isGameOver()) {
            return List.of();
        }
        Optional<Vehicle> found = board.findVehicle(vehicleId);
        if (found.isEmpty()) {
            return List.of();
        }
        return determinePossibleMoves(found.get());
    }

    /**
     * Kiszamolja egy jarmu osszes szabalyos csusztatasi lepeset (beleertve a kilepest is).
     */
    public List<Move> determinePossibleMoves(Vehicle vehicle) {
        if (board.isGameOver()) {
            return List.of();
        }
        Set<Position> occupiedByOthers = occupiedPositionsExcept(vehicle.getId());
        List<Move> moves = new ArrayList<>();

        Direction[] directions = vehicle.getOrientation() == Orientation.HORIZONTAL
                ? new Direction[]{Direction.LEFT, Direction.RIGHT}
                : new Direction[]{Direction.UP, Direction.DOWN};

        for (Direction dir : directions) {
            Position cursor = vehicle.leadingPosition(dir);
            int step = 1;
            while (true) {
                Position next = cursor.moved(dir, 1);
                if (!isInside(board, next) || occupiedByOthers.contains(next)) {
                    break;
                }
                moves.add(new Move(vehicle.getId(), dir, step, false));
                cursor = next;
                step++;
            }

            if (canExitInDirection(vehicle, dir, cursor)) {
                moves.add(new Move(vehicle.getId(), dir, step, true));
            }
        }
        return Collections.unmodifiableList(moves);
    }

    public List<Move> determineAllPossibleMoves() {
        if (board.isGameOver()) {
            return List.of();
        }
        List<Move> allMoves = new ArrayList<>();
        for (Vehicle v : board.getVehicles()) {
            allMoves.addAll(determinePossibleMoves(v));
        }
        return Collections.unmodifiableList(allMoves);
    }

    public boolean isMoveLegal(Move move) {
        if (move == null || board.isGameOver()) {
            return false;
        }
        return determinePossibleMoves(move.getVehicleId()).contains(move);
    }

    public Move resolveMove(String vehicleId, Direction direction, int steps) {
        Move normal = new Move(vehicleId, direction, steps, false);
        if (isMoveLegal(normal)) {
            return normal;
        }
        Move exit = new Move(vehicleId, direction, steps, true);
        if (isMoveLegal(exit)) {
            return exit;
        }
        throw new IllegalMoveException("Szabálytalan lépés: "
                + vehicleId + " " + direction.getHungarianLabel() + " " + steps);
    }

    public Move resolveExitMove(String vehicleId) {
        return determinePossibleMoves(vehicleId).stream()
                .filter(Move::isExitMove)
                .findFirst()
                .orElseThrow(() -> new IllegalMoveException(
                        "A(z) " + vehicleId + " jármű ebben a körben nem vezethető ki a kijáratán."));
    }

    public Board doMove(Move move) {
        if (!isMoveLegal(move)) {
            throw new IllegalMoveException("A lépés nem hajtható végre a jelenlegi táblán: " + move);
        }

        List<Vehicle> updatedVehicles = new ArrayList<>(board.getVehicles().size());
        PlayerType winner = null;
        PlayerType nextPlayer = board.getCurrentPlayer().opponent();

        for (Vehicle v : board.getVehicles()) {
            if (v.getId().equals(move.getVehicleId())) {
                if (move.isExitMove()) {
                    winner = v.getRole() == VehicleRole.HERO_HUMAN ? PlayerType.HUMAN : PlayerType.AI;
                    nextPlayer = board.getCurrentPlayer();
                } else {
                    updatedVehicles.add(v.moved(move.getDirection(), move.getSteps()));
                }
            } else {
                updatedVehicles.add(v);
            }
        }

        board = board.withUpdatedState(updatedVehicles, nextPlayer, winner);
        LOGGER.info("Lépés végrehajtva: {} -> győztes={}", move, winner);
        return board;
    }

    /**
     * Veletlen jarmu + veletlen ervenyes lepes kivalasztasa az AI-nak.
     */
    public Optional<Move> chooseRandomAiMove() {
        if (board.isGameOver() || board.getVehicles().isEmpty()) {
            return Optional.empty();
        }

        List<Vehicle> candidates = new ArrayList<>(board.getVehicles());
        while (!candidates.isEmpty()) {
            int idx = random.nextInt(candidates.size());
            Vehicle chosen = candidates.remove(idx);
            List<Move> moves = determinePossibleMoves(chosen);
            if (!moves.isEmpty()) {
                return Optional.of(moves.get(random.nextInt(moves.size())));
            }
        }
        return Optional.empty();
    }

    public Optional<Move> doRandomAiMove() {
        if (board.isGameOver() || board.getCurrentPlayer() != PlayerType.AI) {
            return Optional.empty();
        }
        Optional<Move> chosen = chooseRandomAiMove();
        chosen.ifPresent(this::doMove);
        return chosen;
    }

    private boolean canExitInDirection(Vehicle vehicle, Direction dir, Position furthestReachableLeadingCell) {
        if (vehicle.getRole() == VehicleRole.OBSTACLE) {
            return false;
        }
        PlayerType owner = vehicle.getRole() == VehicleRole.HERO_HUMAN ? PlayerType.HUMAN : PlayerType.AI;
        if (board.getCurrentPlayer() != owner) {
            return false;
        }
        Exit exit = board.exitForRole(vehicle.getRole());
        if (exit == null || exit.getExitDirection() != dir) {
            return false;
        }
        return furthestReachableLeadingCell.equals(exit.getPosition());
    }

    private Set<Position> occupiedPositionsExcept(String excludedVehicleId) {
        Set<Position> occupied = new HashSet<>();
        for (Vehicle v : board.getVehicles()) {
            if (!v.getId().equals(excludedVehicleId)) {
                occupied.addAll(v.occupiedPositions());
            }
        }
        return occupied;
    }

    private static boolean isInside(Board board, Position pos) {
        return pos.getRow() >= 0 && pos.getRow() < board.getRows()
                && pos.getCol() >= 0 && pos.getCol() < board.getCols();
    }
}
