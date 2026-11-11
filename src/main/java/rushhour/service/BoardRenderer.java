package rushhour.service;

import rushhour.model.Board;
import rushhour.model.Direction;
import rushhour.model.Exit;
import rushhour.model.Position;
import rushhour.model.Vehicle;

import java.util.HashMap;
import java.util.Map;

/**
 * Konzolos tabla kirajzolas.
 */
public final class BoardRenderer {

    private BoardRenderer() {
    }

    public static String render(Board board) {
        int rows = board.getRows();
        int cols = board.getCols();

        Map<Position, String> cellLabels = new HashMap<>();
        for (Vehicle v : board.getVehicles()) {
            String label = v.getId().substring(0, 1);
            for (Position pos : v.occupiedPositions()) {
                cellLabels.put(pos, label);
            }
        }

        StringBuilder sb = new StringBuilder();
        sb.append("     ");
        for (int c = 0; c < cols; c++) {
            sb.append(String.format("%-2s", CoordinateConverter.columnToLetters(c)));
        }
        sb.append('\n');

        appendHorizontalBorder(sb, cols, board, Direction.UP);

        for (int r = 0; r < rows; r++) {
            sb.append(String.format("%2d ", r + 1));
            sb.append(leftMarker(board, r));
            sb.append(' ');
            for (int c = 0; c < cols; c++) {
                String cell = cellLabels.getOrDefault(new Position(r, c), ".");
                sb.append(cell).append(' ');
            }
            sb.append(rightMarker(board, r));
            sb.append('\n');
        }

        appendHorizontalBorder(sb, cols, board, Direction.DOWN);

        sb.append("Következik: ").append(board.getCurrentPlayer().getDisplayName());
        if (board.getHumanExit() != null) {
            sb.append(" | Játékos (A) kijárat: ")
                    .append(CoordinateConverter.toNotation(board.getHumanExit().getPosition()))
                    .append(" ").append(board.getHumanExit().getExitDirection().getHungarianLabel());
        }
        if (board.getAiExit() != null) {
            sb.append(" | Gép (B) kijárat: ")
                    .append(CoordinateConverter.toNotation(board.getAiExit().getPosition()))
                    .append(" ").append(board.getAiExit().getExitDirection().getHungarianLabel());
        }
        if (board.isGameOver()) {
            sb.append(" | GYŐZTES: ").append(board.getWinner().getDisplayName());
        }
        return sb.toString();
    }

    private static void appendHorizontalBorder(StringBuilder sb, int cols, Board board, Direction dir) {
        sb.append("   +-");
        for (int c = 0; c < cols; c++) {
            char marker = '-';
            if (isVerticalExitAt(board.getHumanExit(), dir, c, board.getRows())
                    || isVerticalExitAt(board.getAiExit(), dir, c, board.getRows())) {
                marker = dir == Direction.UP ? '^' : 'v';
            }
            sb.append(marker).append('-');
        }
        sb.append("+\n");
    }

    private static boolean isVerticalExitAt(Exit exit, Direction dir, int col, int rows) {
        if (exit == null || exit.getExitDirection() != dir) {
            return false;
        }
        int expectedRow = dir == Direction.UP ? 0 : rows - 1;
        return exit.getPosition().getRow() == expectedRow && exit.getPosition().getCol() == col;
    }

    private static char leftMarker(Board board, int row) {
        if (isHorizontalExitAt(board.getHumanExit(), Direction.LEFT, row, 0)) {
            return '<';
        }
        if (isHorizontalExitAt(board.getAiExit(), Direction.LEFT, row, 0)) {
            return '<';
        }
        return '|';
    }

    private static char rightMarker(Board board, int row) {
        int lastCol = board.getCols() - 1;
        if (isHorizontalExitAt(board.getHumanExit(), Direction.RIGHT, row, lastCol)) {
            return '>';
        }
        if (isHorizontalExitAt(board.getAiExit(), Direction.RIGHT, row, lastCol)) {
            return '>';
        }
        return '|';
    }

    private static boolean isHorizontalExitAt(Exit exit, Direction dir, int row, int col) {
        return exit != null
                && exit.getExitDirection() == dir
                && exit.getPosition().getRow() == row
                && exit.getPosition().getCol() == col;
    }
}
